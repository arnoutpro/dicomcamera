const {chromium}=require('playwright');const fs=require('fs');
const R=require('path').resolve(__dirname,'../..')+'/';
const font=f=>'data:font/ttf;base64,'+fs.readFileSync(R+'app/src/main/res/font/'+f).toString('base64');
const icon='data:image/png;base64,'+fs.readFileSync(R+'branding/app-icon-512.png').toString('base64');
const css=`@font-face{font-family:S;font-weight:700;src:url(${font('sansation_bold.ttf')})}@font-face{font-family:S;font-weight:400;src:url(${font('sansation_regular.ttf')})}
body{margin:0}.b{position:relative;overflow:hidden;font-family:S;color:#fff;background:radial-gradient(circle at 18% 30%,#312E81 0%,#14143A 45%,#020617 100%);display:flex;align-items:center}
.glow{position:absolute;right:-10%;top:-40%;width:70%;height:180%;background:radial-gradient(circle,rgba(45,212,191,.22),rgba(45,212,191,0) 60%)}
.t{position:relative}.n{font-weight:700;letter-spacing:-.5px}.s{font-weight:400;color:#CFFAF0}.g{color:#A5B4FC}`;
const pages=[
['branding/github-banner-1280x640.png',1280,640,`<div class=b style="width:1280px;height:640px"><div class=glow></div><img src="${icon}" style="position:relative;width:400px;height:400px;margin-left:96px;filter:drop-shadow(0 20px 40px rgba(0,0,0,.5))"><div class=t style="margin-left:72px"><div class=n style="font-size:92px">Arnout.pro</div><div class=s style="font-size:52px;margin-top:6px">DICOM Camera</div><div class=g style="font-size:27px;margin-top:30px;line-height:1.45">Android clinical camera<br>Vendor-independent DICOM · privacy by design</div></div></div>`],
['branding/readme-hero-1280x320-v2.png',1280,320,`<div class=b style="width:1280px;height:320px"><div class=glow></div><img src="${icon}" style="position:relative;width:224px;height:224px;margin-left:80px;filter:drop-shadow(0 12px 24px rgba(0,0,0,.5))"><div class=t style="margin-left:56px"><div class=n style="font-size:66px">Arnout.pro</div><div class=s style="font-size:38px;margin-top:2px">DICOM Camera</div><div class=g style="font-size:21px;margin-top:14px">Android clinical camera · vendor-independent DICOM · privacy by design</div></div></div>`],
['branding/play-store/feature-graphic-1024x500.png',1024,500,`<div class=b style="width:1024px;height:500px"><div class=glow></div><img src="${icon}" style="position:relative;width:320px;height:320px;margin-left:76px;filter:drop-shadow(0 16px 32px rgba(0,0,0,.5))"><div class=t style="margin-left:56px"><div class=n style="font-size:72px">Arnout.pro</div><div class=s style="font-size:42px;margin-top:4px">DICOM Camera</div><div class=g style="font-size:22px;margin-top:22px;line-height:1.45">Clinical photo &amp; video for any<br>standards-compliant PACS</div></div></div>`]];
(async()=>{const b=await chromium.launch();
for(const [f,w,h,html] of pages){const p=await b.newPage({viewport:{width:w,height:h}});
 await p.setContent(`<style>${css}</style>${html}`);await p.waitForTimeout(500);await p.screenshot({path:R+f});}
await b.close()})();
