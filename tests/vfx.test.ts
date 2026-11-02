import {test} from 'node:test';
import assert from 'node:assert/strict';
import {Vfx} from '../src/vfx.ts';
import {normalizeConfig} from '../src/config.ts';
const rect=(x:number,y=0)=>({x,y,width:10,height:20});
const near=(a:number,b:number)=>assert.ok(Math.abs(a-b)<1e-8,`${a} != ${b}`);
test('railgun uses cell-scaled emission, original ring size and independent lifetime',()=>{
 const v=new Vfx(normalizeConfig({vfx:'railgun',particleDensity:1,particleCurl:0,particlePhase:0}));
 v.move(1,rect(0),rect(40),10,20,'red');
 let p=v.shapes();assert.equal(p.length,2);near(p[0].x,25);near(p[0].y,10);
 near(p[0].size,2.5);near(p[0].stroke,4);near(p[0].alpha,100/255);
 v.step(.1);p=v.shapes();near(p[1].y,12);near(p[1].size,4);
 assert.equal(p[1].color,'red');assert.equal(v.active,true);
 v.step(.5);assert.equal(v.active,false);assert.deepEqual(v.shapes(),[]);
});
test('fractional short movements accumulate emission without inventing particles at rest',()=>{
 const v=new Vfx(normalizeConfig({vfx:'railgun',particleDensity:1}));
 v.move(1,rect(0),rect(10),10,20,'red');assert.equal(v.shapes().length,0);
 v.move(1,rect(10),rect(20),10,20,'red');assert.equal(v.shapes().length,1);
 for(let i=0;i<100;i++)v.move(1,rect(20),rect(20),10,20,'blue');
 assert.equal(v.shapes().length,1);assert.equal(v.shapes()[0].color,'red');
});
test('all highlight shapes expand and fade by the original quadratic envelope',()=>{
 for(const mode of ['sonicboom','ripple','wireframe']){
  const v=new Vfx(normalizeConfig({vfx:mode}));v.move(1,rect(0),rect(40),10,20,'red');v.step(.1);
  const [s]=v.shapes();near(s.x,45);near(s.y,10);near(s.size,30);near(s.alpha,150/255);
  assert.equal(s.kind,mode==='wireframe'?'rect':'oval');near(s.stroke,mode==='sonicboom'?0:4);
  v.step(.1);assert.equal(v.active,false);
 }
});
test('torpedo travels backwards, pixiedust falls and modes combine under one editor budget',()=>{
 for(const mode of ['torpedo','pixiedust']){
  const v=new Vfx(normalizeConfig({vfx:mode,particleDensity:1,particleCurl:0}));
  v.move(1,rect(0),rect(100),10,20,'red');const before=v.shapes().at(-1)!;v.step(.01);const after=v.shapes().at(-1)!;
  if(mode==='torpedo')assert.ok(after.x<before.x);else {assert.ok(after.y>before.y);assert.equal(after.kind,'rect');near(after.size,2);}
 }
 const v=new Vfx(normalizeConfig({vfx:['railgun','torpedo','pixiedust'],particleCount:12,particleDensity:100}));
 for(let caret=0;caret<20;caret++)v.move(caret,rect(0),rect(1e7),10,20,'red');
 assert.equal(v.shapes().length,12);v.clear();assert.equal(v.active,false);
});
test('translation and caret removal do not create ghost effects',()=>{
 const v=new Vfx(normalizeConfig({vfx:['railgun','ripple'],particleDensity:1}));
 v.move(1,rect(0),rect(20),10,20,'red');const before=v.shapes();
 v.translate(10,-30);const after=v.shapes();assert.equal(after.length,before.length);
 before.forEach((p,i)=>{near(after[i].x,p.x+10);near(after[i].y,p.y-30);});
 v.forget(1);assert.equal(v.active,false);
});
test('invalid settings are finite and known combined modes survive repeated normalization',()=>{
 const c=normalizeConfig({vfx:['railgun','bogus','ripple','railgun'],particleLifetime:NaN,particleDensity:Infinity,particleCount:-1,highlightLifetime:0});
 assert.deepEqual(c.vfx,['railgun','ripple']);assert.deepEqual(normalizeConfig(c),c);
 const v=new Vfx(c);v.move(1,rect(0),rect(100),10,20,'red');assert.equal(v.active,false);
});
