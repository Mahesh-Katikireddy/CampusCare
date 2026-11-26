import {test} from 'node:test';import assert from 'node:assert/strict';import {scorePriority,pickTechnician,transitions,ticketLocation} from '../src/domain.mjs';
test('critical infrastructure serving many users is P0',()=>assert.deepEqual(scorePriority(5,100,5),{score:100,priority:'P0'}));
test('low severity is not escalated unnecessarily',()=>assert.deepEqual(scorePriority(1,1,1),{score:21,priority:'P3'}));
test('assignment respects availability, skill and current workload',()=>{const techs=[{id:1,name:'A',specialty:'Electrical',available:true},{id:2,name:'B',specialty:'Electrical',available:true},{id:3,name:'C',specialty:'Electrical',available:false}];assert.equal(pickTechnician('Electrical',techs,[{technicianId:1,status:'IN_PROGRESS'}]).id,2);assert.equal(pickTechnician('Plumbing',techs,[]),undefined);});
test('closed tickets cannot silently reopen',()=>assert.deepEqual(transitions.CLOSED,[]));

test("typed location overrides a registered asset and legacy records remain readable",()=>{const assets=[{id:1,building:"Old Block",location:"Room 1"}];assert.equal(ticketLocation({assetId:1,location:"New Block Z, Room 999"},assets),"New Block Z, Room 999");assert.equal(ticketLocation({assetId:1},assets),"Old Block · Room 1");});
