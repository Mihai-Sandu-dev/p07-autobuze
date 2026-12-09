import csv, json, sys, collections
d=sys.argv[1]; out=sys.argv[2]
stops={r['stop_id']:r for r in csv.DictReader(open(d+'/stops.txt',encoding='utf-8-sig'))}
S=[[r['stop_id'],r['stop_name'],round(float(r['stop_lat']),5),round(float(r['stop_lon']),5)] for r in stops.values() if r['stop_lat']]
trips=[t for t in csv.DictReader(open(d+'/trips.txt',encoding='utf-8-sig')) if t['route_id']=='19']
hs=collections.Counter((t['trip_headsign'],t['direction_id'],t['shape_id']) for t in trips)
print(hs.most_common(12),file=sys.stderr)
target=[k for k in hs if k[0]=='CARTIER MAGNOLIA - MARQUARDT']
key=max(target,key=lambda k:hs[k]); shp=key[2]
trip=[t for t in trips if t['shape_id']==shp and t['trip_headsign']==key[0]][0]['trip_id']
seq=[]
for r in csv.DictReader(open(d+'/stop_times.txt',encoding='utf-8-sig')):
  if r['trip_id']==trip: seq.append((int(r['stop_sequence']),r['stop_id']))
seq.sort(); L=[[stops[s]['stop_name'],round(float(stops[s]['stop_lat']),5),round(float(stops[s]['stop_lon']),5)] for _,s in seq]
pts=[(int(r['shape_pt_sequence']),round(float(r['shape_pt_lat']),5),round(float(r['shape_pt_lon']),5)) for r in csv.DictReader(open(d+'/shapes.txt',encoding='utf-8-sig')) if r['shape_id']==shp]
pts.sort(); P=[[a,b] for _,a,b in pts][::2]
json.dump({'stops':S,'line19':{'headsign':key[0],'stops':L,'shape':P}},open(out,'w'),ensure_ascii=False,separators=(',',':'))
print(len(S),len(L),len(P),[x[0] for x in L],file=sys.stderr)
