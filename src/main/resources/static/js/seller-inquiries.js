function filterInquiries(status , btn) {
    document.querySelectorAll('.filter').forEach(b => b.classList.remove('active')); btn.classList.add('active');
    const items = document.querySelectorAll(conversation);
    let visibleCount = 0;
    items.forEach (item => {
        const itemStatus = item.getAttribute('data-status');
        if(itemStatus === status) {
            item.style.display = 'flex';
            visibleCount++;
        }else{
            item.style.display ='none';
        }
    });
    document.getElementById('emptyState').style.display = visibleCount === 0 ? 'block' : 'none';
}