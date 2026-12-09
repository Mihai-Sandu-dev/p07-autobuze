def lin(c):
    c/=255; return c/12.92 if c<=0.04045 else ((c+0.055)/1.055)**2.4
def L(h):
    h=h.lstrip('#'); r,g,b=(int(h[i:i+2],16) for i in (0,2,4)); return 0.2126*lin(r)+0.7152*lin(g)+0.0722*lin(b)
def cr(a,b):
    x,y=sorted([L(a),L(b)],reverse=True); return (x+0.05)/(y+0.05)
T={
'light':dict(bg='#f5f1ea',surface='#ebe4d8',sunk='#e2dacb',text='#1c1915',muted='#585148',border='#857a6c',divider='#d9cfbf',
  accent='#1b4f7a',on_accent='#ffffff',tile='#a4441e',danger='#b3261e',success='#2a6b3a',warning='#875600',
  board='#1c1915',board_text='#f7f2e8',board_muted='#c2b8a8',amber='#f2b705',on_amber='#1c1915',past='#e4e1dc'),
'dark':dict(bg='#14120f',surface='#1e1b17',sunk='#272320',text='#eee8dd',muted='#b2a897',border='#7d7366',divider='#2e2a25',
  accent='#8fbbe6',on_accent='#0e2236',tile='#e0805a',danger='#ff8a7a',success='#7fcf93',warning='#f0c062',
  board='#0b0a08',board_text='#f7f2e8',board_muted='#b9af9f',amber='#f2b705',on_amber='#1c1915',past='#25231f'),
}
pairs=[('text',['bg','surface','sunk','past']),('muted',['bg','surface','sunk','past']),('border',['bg','surface']),
 ('accent',['bg','surface','past']),('on_accent',['accent']),('tile',['bg','surface']),('danger',['bg','surface']),
 ('success',['bg','surface']),('warning',['bg','surface']),('board_text',['board']),('board_muted',['board']),
 ('amber',['board']),('on_amber',['amber']),('accent',['board']) ]
for th,t in T.items():
    print(f'## {th}')
    for fg,bgs in pairs:
        for b in bgs:
            r=cr(t[fg],t[b]); print(f'{fg:12} {t[fg]} on {b:8} {t[b]}  {r:5.2f}')
# line badge examples (D-071 light rule: white if >=4.5 else black)
print('## badges light (route colors sample)')
for c in ['#7b1fe8','#16a34a','#00ff00','#1e40ff','#ff66cc','#b03a3a','#8c8cc8']:
    w=cr('#ffffff',c); b=cr('#000000',c); print(c, f'white {w:.2f} black {b:.2f} ->', 'white' if w>=4.5 else 'black', f'{max(w,b) if w<4.5 else w:.2f}')
