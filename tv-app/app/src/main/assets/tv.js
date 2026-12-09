(() => {
  if (window.__cloudSaverTV) return;
  const sel = 'a[href],button,input:not([type=hidden]),textarea,select,[tabindex],[role=button],[role=checkbox],[role=radio],[role=option],[role=menuitem],[role=tab],.el-tree-node__content,.el-checkbox,.el-radio,.el-select__wrapper,.van-cell,.van-button,.el-menu-item';
  const style=document.createElement('style');
  style.textContent='[data-cstv-focus="1"]{outline:3px solid #78b5ff!important;outline-offset:3px!important;box-shadow:0 0 0 2px #18283d!important;border-radius:4px;position:relative;z-index:1}button,.el-button,.van-button{min-height:36px} .el-dialog{max-width:90vw!important}';
  (document.head||document.documentElement).append(style);
  let current=null;
  const shown=e=>{const r=e.getBoundingClientRect(),s=getComputedStyle(e);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none'&&!e.closest('[inert],[aria-hidden=true]')&&!e.disabled&&e.getAttribute('aria-disabled')!=='true';};
  const modal=()=>Array.from(document.querySelectorAll('.el-dialog,.van-dialog,.van-popup,[role=dialog]')).filter(shown).pop();
  function candidates(){
    const m=modal(),root=m||document;
    return Array.from(root.querySelectorAll(sel)).filter(e=>shown(e)&&!(e.getAttribute('tabindex')==='-1'&&!e.matches('button,input,a,select,[role],.el-tree-node__content')));
  }
  function focus(e){
    if(!e)return false;
    if(current)current.removeAttribute('data-cstv-focus');
    current=e;e.setAttribute('data-cstv-focus','1');
    if(!e.matches('a,button,input,textarea,select,[tabindex]'))e.setAttribute('tabindex','-1');
    e.focus({preventScroll:true}); e.scrollIntoView({block:'nearest',inline:'nearest'});return true;
  }
  function move(dir){
    const all=candidates();if(!all.length)return false;
    if(!current||!all.includes(current))return focus(all.find(e=>e.matches('input[type=text],input[type=search],input:not([type])'))||all[0]);
    const r=current.getBoundingClientRect(),x=r.left+r.width/2,y=r.top+r.height/2;
    let best=null,score=Infinity;
    all.forEach(e=>{if(e===current||e.contains(current)||current.contains(e))return;
      const q=e.getBoundingClientRect(),dx=q.left+q.width/2-x,dy=q.top+q.height/2-y;
      const primary=dir==='left'?-dx:dir==='right'?dx:dir==='up'?-dy:dy;
      const cross=Math.abs(dir==='left'||dir==='right'?dy:dx);
      if(primary<=3)return;
      const cost=primary+cross*2+cross*cross/(primary+10);
      if(cost<score){score=cost;best=e;}
    });
    if(best)return focus(best);
    const scroll=current.closest('.el-scrollbar__wrap,.pc-resources__content,#app');
    if(dir==='up'||dir==='down'){(scroll||document.scrollingElement).scrollBy(0,dir==='up'?-180:180);}
    return false;
  }
  function activate(){
    const all=candidates();
    if(!current||!all.includes(current)){focus(all[0]);return {kind:'none'};}
    const e=current;
    if(e.matches('textarea,input:not([type=checkbox]):not([type=radio]):not([type=button]):not([type=submit]):not([type=file]):not([type=range]):not([readonly])')){
      const password=e.type==='password';
      return {kind:'text',value:password?'':e.value||'',password,placeholder:e.placeholder||'输入内容'};
    }
    e.click();return {kind:'click'};
  }
  function setText(v){
    if(!current||!current.isConnected||!current.matches('input,textarea'))return false;
    const proto=current.matches('textarea')?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;
    Object.getOwnPropertyDescriptor(proto,'value').set.call(current,v);
    current.dispatchEvent(new Event('input',{bubbles:true}));
    current.dispatchEvent(new Event('change',{bubbles:true}));
    current.focus();return true;
  }
  function back(){
    const m=modal();if(!m)return false;
    const close=m.querySelector('.el-dialog__headerbtn,.van-popup__close-icon,[aria-label="Close"],[aria-label="关闭"]');
    if(close&&shown(close)){close.click();return true;}
    const cancel=Array.from(m.querySelectorAll('button')).find(e=>/取消|cancel/i.test(e.textContent));
    if(cancel){cancel.click();return true;}return false;
  }
  window.__cloudSaverTV={move,activate,setText,back};
  document.addEventListener('focusin',ev=>{if(ev.target.matches(sel)&&shown(ev.target)){if(current)current.removeAttribute('data-cstv-focus');current=ev.target;current.setAttribute('data-cstv-focus','1');}});
})()
