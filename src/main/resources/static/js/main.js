// Site-wide interactions: theme toggle, mobile menu
document.addEventListener('DOMContentLoaded',()=>{
  const themeToggle=document.getElementById('themeToggle');
  const themeIcon=document.getElementById('themeIcon');
  themeToggle?.addEventListener('click',()=>{
    document.body.classList.toggle('dark-mode');
    if(document.body.classList.contains('dark-mode')) themeIcon.className='fas fa-moon'; else themeIcon.className='fas fa-sun';
  });

  const hamburger=document.getElementById('hamburger');
  const navLinks=document.getElementById('navLinks');
  hamburger?.addEventListener('click',()=>{
    navLinks.classList.toggle('open');
    hamburger.classList.toggle('is-active');
  });

  // Smooth internal link scrolling
  document.querySelectorAll('a[href^="#"]').forEach(a=>{
    a.addEventListener('click',e=>{e.preventDefault();const t=document.querySelector(a.getAttribute('href'));t?.scrollIntoView({behavior:'smooth'});});
  });
});
