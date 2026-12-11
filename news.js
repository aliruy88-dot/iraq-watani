(function(){
function esc(s){return String(s).replace(/[&<>"]/g,function(c){return{'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]})}
fetch('news.json?t='+Date.now()).then(function(r){return r.ok?r.json():[]}).then(function(list){
if(!list.length)return;
var h=document.querySelector('#home .hero');if(!h)return;
var d=document.createElement('div');d.className='c';
d.innerHTML='<div class="box"><h2>📰 آخر الأخبار</h2>'+list.map(function(n){return '<div class="note"><b>'+esc(n.title)+'</b><br><small>'+esc(n.date)+'</small><p style="margin:4px 0 0">'+esc(n.text)+'</p></div>'}).join('')+'</div>';
h.parentNode.insertBefore(d,h.nextSibling);
}).catch(function(){});
})();
