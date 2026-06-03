// Landing page animations: stat counters and demo button
document.addEventListener('DOMContentLoaded',()=>{
  // Count up
  const counters=document.querySelectorAll('.stat-num');
  counters.forEach(el=>{
    const target=parseInt(el.dataset.target||'0',10);
    let v=0;const step=Math.max(1,Math.floor(target/120));
    const iv=setInterval(()=>{v+=step; if(v>=target){v=target; clearInterval(iv);} el.textContent=v.toLocaleString();},12);
  });

  // Watch demo scroll
  const watchBtn=document.getElementById('watchDemoBtn');
  watchBtn?.addEventListener('click',()=>{document.getElementById('how-it-works')?.scrollIntoView({behavior:'smooth'});});
});
