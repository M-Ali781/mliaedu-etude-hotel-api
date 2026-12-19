"""Compare les quatre interfaces du service hôtel local."""
import argparse, csv, json, math, statistics, subprocess, sys, time, os
from pathlib import Path
from urllib.request import Request, urlopen
from xml.etree import ElementTree as ET
from concurrent.futures import ThreadPoolExecutor

parser=argparse.ArgumentParser()
parser.add_argument('--iterations',type=int,default=3)
parser.add_argument('--workers',type=int,default=1)
parser.add_argument('--sizes',default='1024,10240,102400')
args=parser.parse_args()
generated=Path(__file__).parent/'generated'
generated.mkdir(exist_ok=True)
subprocess.run([sys.executable,'-m','grpc_tools.protoc','-Isrc/main/proto',
                '--python_out='+str(generated),'--grpc_python_out='+str(generated),
                'src/main/proto/hotel.proto'],check=True)
sys.path.insert(0,str(generated))
import grpc, hotel_pb2 as pb, hotel_pb2_grpc as rpc
from xml.sax.saxutils import escape

def http(path,method='GET',data=None,ctype='application/json'):
    if data is not None and not isinstance(data,bytes): data=json.dumps(data).encode()
    with urlopen(Request(os.environ.get('HOTEL_HTTP','http://localhost:8090')+path,data=data,method=method,
                         headers={'Content-Type':ctype}),timeout=30) as r:
        raw=r.read()
        return json.loads(raw) if ctype=='application/json' and raw else raw

def soap(op,data):
    body=''.join('<h:'+k+'>'+escape(str(v))+'</h:'+k+'>' for k,v in data.items())
    if op in ('get','delete'): body=str(data['id'])
    if op=='update':
        body='<h:id>'+str(data['id'])+'</h:id><h:data>'+''.join(
            '<h:'+k+'>'+escape(str(v))+'</h:'+k+'>' for k,v in data['data'].items())+'</h:data>'
    xml=('<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" xmlns:h="http://example.com/hotel">'
         '<s:Body><h:'+op+'Request>'+body+'</h:'+op+'Request></s:Body></s:Envelope>').encode()
    raw=http('/ws','POST',xml,'text/xml')
    return ET.fromstring(raw).find('.//{http://example.com/hotel}'+op+'Response')

def graph(query,variables):
    r=http('/graphql','POST',{'query':query,'variables':variables})
    if 'errors' in r: raise RuntimeError(r['errors'])
    return r['data']

channel=grpc.insecure_channel(os.environ.get('HOTEL_GRPC','localhost:9090'))
stub=rpc.HotelBookingsStub(channel)
def run(case):
    protocol,size,iteration=case
    data={'client':'Client '+str(iteration),'room':'Double','startDate':'2027-01-10',
          'endDate':'2027-01-13','details':'x'*size}
    results=[]
    def measure(op,fn):
        start=time.perf_counter();value=fn()
        results.append((protocol,size,op,(time.perf_counter()-start)*1000))
        return value
    if protocol=='REST':
        i=measure('create',lambda:http('/api/reservations','POST',data))['id']
        measure('get',lambda:http('/api/reservations/'+str(i)))
        measure('update',lambda:http('/api/reservations/'+str(i),'PUT',data))
        measure('delete',lambda:http('/api/reservations/'+str(i),'DELETE'))
    elif protocol=='GraphQL':
        i=measure('create',lambda:graph('mutation($v:ReservationInput!){saveReservation(input:$v){id}}',{'v':data}))['saveReservation']['id']
        measure('get',lambda:graph('query($id:ID!){reservation(id:$id){id client room details}}',{'id':i}))
        measure('update',lambda:graph('mutation($v:ReservationInput!){saveReservation(input:$v){id}}',{'v':dict(data,id=i)}))
        measure('delete',lambda:graph('mutation($id:ID!){deleteReservation(id:$id)}',{'id':i}))
    elif protocol=='SOAP':
        i=measure('create',lambda:soap('create',data)).text
        measure('get',lambda:soap('get',{'id':i}))
        measure('update',lambda:soap('update',{'id':i,'data':data}))
        measure('delete',lambda:soap('delete',{'id':i}))
    else:
        msg=pb.BookingRequest(**data)
        i=measure('create',lambda:stub.Create(msg)).reservation.id
        measure('get',lambda:stub.Get(pb.BookingId(id=i)))
        msg.id=i
        measure('update',lambda:stub.Update(msg))
        measure('delete',lambda:stub.Delete(pb.BookingId(id=i)))
    return results

cases=[(p,int(s),i) for p in ['REST','SOAP','GraphQL','gRPC']
       for s in args.sizes.split(',') for i in range(args.iterations)]
start=time.perf_counter()
with ThreadPoolExecutor(max_workers=args.workers) as pool:
    rows=[r for group in pool.map(run,cases) for r in group]
elapsed=time.perf_counter()-start
with open('benchmark-results.csv','w',newline='',encoding='utf-8') as f:
    w=csv.writer(f);w.writerow(['protocol','bytes','operation','mean_ms','p95_ms','p99_ms','samples'])
    for key in sorted(set(r[:3] for r in rows)):
        values=sorted(r[3] for r in rows if r[:3]==key)
        percentile=lambda p: values[max(0,math.ceil(p*len(values))-1)]
        w.writerow([*key,round(statistics.mean(values),2),round(percentile(.95),2),round(percentile(.99),2),len(values)])
print(f'{len(rows)} operations in {elapsed:.2f}s, {len(rows)/elapsed:.2f} operations/s')
print('Results: benchmark-results.csv')
