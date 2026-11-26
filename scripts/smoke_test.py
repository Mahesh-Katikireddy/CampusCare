"""Verify login -> report -> technician repair -> reporter confirmation on the running local stack."""
import json, os, urllib.request, urllib.error
from pathlib import Path
BASE=os.getenv('CAMPUS_API_BASE','http://localhost:8080')
DIRECTORY=os.getenv('CAMPUS_DIRECTORY_BASE',BASE)
TICKETS=os.getenv('CAMPUS_TICKET_BASE',BASE)
REPORTS=os.getenv('CAMPUS_REPORT_BASE',BASE)
def call(path,method='GET',body=None,token=None):
    base=TICKETS if path.startswith('/tickets') else REPORTS if path.startswith('/reports') else DIRECTORY
    headers={'Content-Type':'application/json'}
    if token: headers['Authorization']='Bearer '+token
    req=urllib.request.Request(base+'/api'+path,data=json.dumps(body).encode() if body is not None else None,method=method,headers=headers)
    with urllib.request.urlopen(req,timeout=20) as response:
        return json.load(response) if response.status!=204 else None

def rejected(code,path,method='GET',body=None,token=None):
    try:call(path,method,body,token)
    except urllib.error.HTTPError as e:
        assert e.code==code,(path,e.code,code)
        return
    raise AssertionError('Request unexpectedly accepted: '+path)

def run():
    password=os.getenv('CAMPUS_DEMO_PASSWORD','Campus@123')
    config=Path(__file__).resolve().parents[1]/'.env'
    if config.exists() and 'CAMPUS_DEMO_PASSWORD' not in os.environ:
        for line in config.read_text().splitlines():
            if line.startswith('CAMPUS_DEMO_PASSWORD='):password=line.split('=',1)[1].strip().strip('"').strip("'")
    def login(email):return call('/auth/login','POST',{'email':email,'password':password})
    rejected(401,'/tickets')
    student=login('mahesh@campus.edu');admin=login('niharika@campus.edu');staff=login('sai@campus.edu')
    st=student['token'];ad=admin['token'];sf=staff['token']
    t=call('/tickets','POST',{'title':'[SMOKE TEST] Reporter-verified classroom repair','description':'Local development workflow verification.','location':'Block D, floor 2, Room 302','category':'Electrical','importance':5,'severity':5,'affectedUsers':100,'reporterId':staff['user']['id']},st)
    assert t['reporterId']==student['user']['id'] and t['score']==100 and t['status']=='ASSIGNED',t
    tech_record=next(x for x in call('/technicians',token=ad) if x['id']==t['technicianId'])
    tech=login(tech_record['email']);tt=tech['token']
    assert all(x['technicianId']==tech['user']['technicianId'] for x in call('/tickets',token=tt))
    rejected(403,'/tickets/'+str(t['id']),token=sf)
    for status in ['IN_PROGRESS','RESOLVED']:
        t=call('/tickets/'+str(t['id']),'PATCH',{'status':status,'technicianId':t['technicianId'],'resolution':'Replaced the classroom light and tested operation.' if status=='RESOLVED' else ''},tt)
        assert t['status']==status,t
    rejected(403,'/tickets/'+str(t['id']),'PATCH',{'status':'CLOSED','technicianId':t['technicianId'],'resolution':t['resolution']},tt)
    rejected(403,'/tickets/'+str(t['id'])+'/verify','POST',{'approved':True,'note':'Not the reporter'},sf)
    t=call('/tickets/'+str(t['id'])+'/verify','POST',{'approved':False,'note':'Please inspect the switch as well.'},st)
    assert t['status']=='IN_PROGRESS' and t['resolvedAt'] is None,t
    t=call('/tickets/'+str(t['id']),'PATCH',{'status':'RESOLVED','technicianId':t['technicianId'],'resolution':'Replaced switch, tested together with the light.'},tt)
    t=call('/tickets/'+str(t['id'])+'/verify','POST',{'approved':True,'note':'Verified at the location. Working now.'},st)
    assert t['status']=='CLOSED' and t['verifiedBy']==student['user']['id'] and t['verifiedAt'],t
    report=call('/reports',token=ad)
    assert report['total']>=1
    for token in [st,ad,sf,tt]:call('/auth/logout','POST',token=token)
    rejected(401,'/auth/me',token=st)
    print('PASS: login, ownership, assignment, technician repair, reporter rejection, verified closure, reports and logout. Sample ticket:',t['id'])
if __name__=='__main__':run()
