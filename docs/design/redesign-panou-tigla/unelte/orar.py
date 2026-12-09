import csv,sys,json,collections
d=sys.argv[1]
cal={r['service_id']:r for r in csv.DictReader(open(d+'/calendar.txt',encoding='utf-8-sig'))}
trips={t['trip_id']:t for t in csv.DictReader(open(d+'/trips.txt',encoding='utf-8-sig')) if t['route_id']=='19' and t['trip_headsign']=='CARTIER MAGNOLIA - MARQUARDT'}
res=collections.defaultdict(lambda:collections.defaultdict(list))
for r in csv.DictReader(open(d+'/stop_times.txt',encoding='utf-8-sig')):
  if r['trip_id'] in trips and r['stop_id']=='1051':
    sid=trips[r['trip_id']]['service_id']; h,m,_=r['departure_time'].split(':')
    res[sid][int(h)].append(m)
for sid in res:
  print(sid, {k:sorted(v) for k,v in sorted(res[sid].items())})
