'use strict';
/* Simulasi frontend saja. Autentikasi, pembayaran, stok dan otorisasi harus diproses di server. */
(()=>{
    const $=(s)=>document.querySelector(s), $$=(s)=>[...document.querySelectorAll(s)];
    const KEY='sawitmart-thymeleaf-demo-v1', SESSION='sawitmart-thymeleaf-session';
    const original=window.SAWIT_PRODUCTS||[];
    let state;
    try{
        state=JSON.parse(localStorage.getItem(KEY))||{
        }
    }
    catch(_){
        state={
        }
    };
    if(!Array.isArray(state.products))state.products=structuredClone(original);
    // Sekali saja: sinkronkan enam foto baru tanpa menghapus transaksi, stok berjalan, atau keranjang.
    const PHOTO_REVISION = 2;
    if (state.catalogPhotoRevision !== PHOTO_REVISION) {
        const updatedIds = new Set([1, 2, 3, 5, 8, 9]);
        for (const fresh of original) {
            if (!updatedIds.has(fresh.id)) continue;
            const saved = state.products.find(p => p.id === fresh.id);
            if (!saved) continue;
            // jangan pulihkan produk yang sengaja dihapus admin
            const previousStock = saved.stock;
            Object.assign(saved, fresh);
            saved.stock = previousStock;
            // pertahankan stok setelah pembelian demo
        }
        state.catalogPhotoRevision = PHOTO_REVISION;
        localStorage.setItem(KEY, JSON.stringify(state));
    }
    if(!Array.isArray(state.orders))state.orders=[];
    if(!state.carts||typeof state.carts!=='object')state.carts={
    };
    let account;
    try{
        account=JSON.parse(sessionStorage.getItem(SESSION)||'null')
    }
    catch(_){
        account=null
    }
    const page=document.body.dataset.page, role=document.body.dataset.role;
    const money=n=>'Rp'+Number(n).toLocaleString('id-ID');
    const escape=s=>String(s??'').replace(/[&<>"']/g, c=>({
        '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;'
    }
    [c]));
    const save=()=>localStorage.setItem(KEY, JSON.stringify(state));
    function toast(text){
        const t=$('#toast');
        if(!t)return;
        t.textContent=text;
        t.classList.add('show');
        clearTimeout(window.__sawitToast);
        window.__sawitToast=setTimeout(()=>t.classList.remove('show'), 3000)
    }
    function image(p){
        const url=escape(p.image||p.fallback||'/images/product-1.svg');
        const fallback=escape(p.fallback||'/images/product-1.svg');
        return `<img src="${url}" alt="Foto produk ${escape(p.name)}" loading="lazy" onerror="this.onerror=null;this.src='${fallback}'">`
    }
    function cart(){
        const id=account?.email||'guest';
        return state.carts[id]||(state.carts[id]={
        })
    }
    function product(id){
        return state.products.find(p=>p.id===Number(id))
    }
    function countItems(){
        return Object.values(cart()).reduce((a, b)=>a+b, 0)
    }
    function navCount(){
        const c=$('#navCartCount');
        if(c)c.textContent=countItems()
    }
    function add(id, qty=1){
        const p=product(id);
        if(!p)return toast('Produk tidak ditemukan');
        const c=cart();
        const count=(c[id]||0)+qty;
        if(count>p.stock)return toast('Jumlah melebihi stok produk');
        c[id]=count;
        save();
        navCount();
        toast(`${p.name} ditambahkan ke keranjang`)
    }
    function update(id, delta){
        const p=product(id), c=cart();
        if(!p)return;
        let n=(c[id]||0)+delta;
        if(n>p.stock)return toast('Stok tidak mencukupi');
        if(n<=0)delete c[id];
        else c[id]=n;
        save();
        navCount();
        renderCart()
    }
    function remove(id){
        delete cart()[id];
        save();
        navCount();
        renderCart()
    }
    function cartRows(){
        return Object.entries(cart()).map(([id, qty])=>({
            p:product(id), qty
        })).filter(x=>x.p&&x.qty>0)
    }
    function cartTotal(){
        return cartRows().reduce((sum, {
            p, qty
        })=>sum+p.price*qty, 0)
    }
    function productCard(p){
        return `<article class="product-card"><a class="product-image" href="/customer/product-detail?id=${encodeURIComponent(p.id)}">${image(p)}</a><div class="product-info"><small>${escape(p.category)} · ${escape(p.unit)} · Stok ${p.stock}</small><h3><a href="/customer/product-detail?id=${encodeURIComponent(p.id)}">${escape(p.name)}</a></h3><div class="product-bottom"><strong class="price">${money(p.price)}</strong><button class="mini-cart" data-add="${p.id}" ${p.stock<=0?'disabled':''}>+ Keranjang</button></div></div></article>`
    }
    function renderHome(){
        let cat='Semua';
        const input=$('#productSearch'), sort=$('#productSort');
        function show(){
            let list=state.products.filter(p=>(cat==='Semua'||p.category===cat)&&(`${p.name} ${p.desc} ${p.category}`).toLowerCase().includes(input.value.toLowerCase()));
            if(sort.value==='low')list.sort((a, b)=>a.price-b.price);
            if(sort.value==='high')list.sort((a, b)=>b.price-a.price);
            $('#resultsCount').textContent=`${list.length} produk ditemukan`;
            $('#productGrid').innerHTML=list.length?list.map(productCard).join(''):'<div class="empty">Produk tidak ditemukan. Coba kata kunci lain.</div>';
            $('#categoryFilters').innerHTML=['Semua', 'Dapur', 'Perawatan', 'Rumah', 'Makanan'].map(x=>`<button class="chip ${cat===x?'active':''}" data-cat="${x}">${x}</button>`).join('')
        }
        input.oninput=show;
        sort.onchange=show;
        $('#categoryFilters').onclick=e=>{
            const b=e.target.closest('[data-cat]');
            if(!b)return;
            cat=b.dataset.cat;
            show()
        };
        show()
    }
    function renderDetail(){
        let id=new URLSearchParams(location.search).get('id');
        let p=product(id);
        if(!p){
            $('#productDetail').innerHTML='<div class="empty">Produk tidak ditemukan. Kembali ke katalog.</div>';
            return
        }
        $('#productDetail').innerHTML=`<div class="detail-image">${image(p)}</div><div class="detail-copy"><span class="eyebrow dark">${escape(p.category)} / ${escape(p.unit)}</span><h1>${escape(p.name)}</h1><p class="muted">${escape(p.desc)}</p><div class="price">${money(p.price)}</div><p>Stok tersedia: <b>${p.stock}</b></p><div class="detail-actions"><label>Jumlah <input type="number" id="detailQty" min="1" max="${p.stock}" value="1" ${p.stock<=0?'disabled':''}></label><button class="btn btn-primary" id="detailAdd" ${p.stock<=0?'disabled':''}>+ Tambah ke Keranjang</button></div><p class="fineprint">${escape(p.photoNote||'Foto produk untuk simulasi katalog SawitMart.')}</p>${p.photoSource?`<a class="back-link" target="_blank" rel="noopener noreferrer" href="${escape(p.photoSource)}">Sumber foto referensi ↗</a>`:''}</div>`;
        $('#detailAdd').onclick=()=>{
            let q=Number($('#detailQty').value);
            if(!Number.isInteger(q)||q<1)return toast('Jumlah harus bilangan bulat positif');
            add(p.id, q)
        }
    }
    function renderCart(){
        if(!$('#cartList'))return;
        let list=cartRows();
        $('#cartList').innerHTML=list.length?list.map(({
            p, qty
        })=>`<div class="cart-row">${image(p)}<div><h3>${escape(p.name)}</h3><p>${escape(p.unit)} · ${money(p.price)} / item</p><button class="remove-btn" data-remove="${p.id}">Hapus produk</button></div><div class="cart-controls"><button class="qty-btn" data-qty="${p.id}" data-delta="-1">−</button><b>${qty}</b><button class="qty-btn" data-qty="${p.id}" data-delta="1">+</button></div></div>`).join(''):'<div class="empty">Keranjang masih kosong. <a href="/customer/home#catalog">Jelajahi katalog →</a></div>';
        $('#cartItemCount').textContent=countItems();
        $('#cartTotal').textContent=money(cartTotal());
        $('#checkoutLink').style.pointerEvents=list.length?'':'none';
        $('#checkoutLink').style.opacity=list.length?'1':'.45'
    }
    function renderCheckout(){
        const rows=cartRows();
        if(!rows.length){
            $('#checkoutSummary').innerHTML='<p class="muted">Keranjang kosong. Tambahkan produk dulu.</p>';
            $('#checkoutForm').querySelector('button[type=submit]').disabled=true;
            return
        }
        $('#checkoutSummary').innerHTML=rows.map(({
            p, qty
        })=>`<div class="summary-line"><span>${escape(p.name)} × ${qty}</span><b>${money(qty*p.price)}</b></div>`).join('');
        $('#checkoutTotal').textContent=money(cartTotal());
        $('#recipientName').value=(account.email||'').split('@')[0];
        $('#checkoutForm').onsubmit=e=>{
            e.preventDefault();
            const name=$('#recipientName').value.trim(), address=$('#shippingAddress').value.trim();
            if(!name||!address)return toast('Isi data pengiriman');
            const items=cartRows();
            if(items.some(({
                p, qty
            })=>qty>p.stock))return toast('Stok telah berubah. Periksa keranjang');
            const order={
                id:'SM-'+Date.now().toString(36).toUpperCase(), customer:account.email, customerName:name, address, date:new Date().toLocaleString('id-ID'), status:'Menunggu Konfirmasi', method:$('#paymentMethod').value, items:items.map(({
                    p, qty
                })=>({
                    productId:p.id, name:p.name, qty, price:p.price
                })), total:cartTotal()
            };
            items.forEach(({
                p, qty
            })=>p.stock-=qty);
            state.orders.unshift(order);
            state.carts[account.email]={
            };
            save();
            location.href='/customer/history'
        }
    }
    function status(o){
        return `<span class="status ${o.status==='Selesai'?'completed':'pending'}">${escape(o.status)}</span>`
    }
    function invoiceHtml(o){
        return `<h2>Invoice SawitMart</h2><p><strong>${escape(o.id)}</strong> · ${escape(o.date)}</p><p>Penerima: ${escape(o.customerName)}<br>Alamat: ${escape(o.address)}<br>Pembayaran: ${escape(o.method)}</p><div class="invoice-items">${o.items.map(i=>`<div class="invoice-line"><span>${escape(i.name)} × ${i.qty}</span><b>${money(i.qty*i.price)}</b></div>`).join('')}</div><div class="invoice-line"><strong>Total belanja</strong><strong class="price">${money(o.total)}</strong></div><p class="fineprint">Invoice untuk simulasi pembelajaran, bukan bukti pembayaran nyata.</p><button class="btn btn-quiet" onclick="window.print()">Cetak ↗</button>`
    }
    function renderHistory(){
        let list=state.orders.filter(o=>o.customer===account.email);
        $('#historyOrders').innerHTML=list.length?list.map(o=>`<article class="order-card"><div><h3>${escape(o.id)}</h3><p>${escape(o.date)} · ${o.items.length} jenis produk · ${escape(o.method)}</p><strong class="price">${money(o.total)}</strong></div><div class="order-info">${status(o)}${o.status==='Selesai'?`<button class="btn btn-outline btn-sm" data-invoice="${escape(o.id)}">Lihat Invoice</button>`:'<small class="muted">Invoice setelah konfirmasi admin</small>'}</div></article>`).join(''):'<div class="empty">Belum ada pesanan. <a href="/customer/home#catalog">Mulai belanja →</a></div>'
    }
    function renderDashboard(){
        if(document.body.dataset.serverStats === 'true') return;
        let pending=state.orders.filter(o=>o.status==='Menunggu Konfirmasi');
        $('#statProducts').textContent=state.products.length;
        $('#statPending').textContent=pending.length;
        $('#statCompleted').textContent=state.orders.filter(o=>o.status==='Selesai').length;
        $('#statOrders').textContent=state.orders.length;
        $('#resetDemo').onclick=()=>{
            if(confirm('Hapus data demo produk, keranjang, dan transaksi?')){
                localStorage.removeItem(KEY);
                location.reload()
            }
        }
    }
    function renderAdminProducts(){
        $('#adminProductCount').textContent=`${state.products.length} produk`;
        $('#adminProductList').innerHTML=state.products.map(p=>`<div class="admin-product">${image(p)}<div class="admin-product-info"><strong>${escape(p.name)}</strong><small>${escape(p.category)} · Stok ${p.stock} · ${money(p.price)}</small></div><div class="admin-product-actions"><button class="btn btn-quiet btn-sm" data-edit="${p.id}">Edit</button><button class="btn btn-outline btn-sm" data-delete="${p.id}">Hapus</button></div></div>`).join('')
    }
    function resetForm(){
        $('#productForm').reset();
        $('#editProductId').value='';
        $('#productFormTitle').textContent='Tambah Produk';
        $('#submitProduct').textContent='Tambah Produk'
    }
    function renderTransactions(){
        const filter=$('#transactionFilter').value;
        const orders=state.orders.filter(o=>filter==='Semua'||o.status===filter);
        $('#transactionList').innerHTML=orders.length?orders.map(o=>`<article class="order-card"><div><h3>${escape(o.id)}</h3><p>${escape(o.customerName)} · ${escape(o.customer)} · ${escape(o.date)}</p><strong class="price">${money(o.total)}</strong></div><div class="order-info">${status(o)}<div><button data-detail-order="${escape(o.id)}" class="btn btn-outline btn-sm">Lihat Detail</button> ${o.status==='Menunggu Konfirmasi'?`<button data-confirm="${escape(o.id)}" class="btn btn-primary btn-sm">Konfirmasi</button>`:''}</div></div></article>`).join(''):'<div class="empty">Belum ada pesanan dengan status tersebut.</div>'
    }
    // Login demo client-side only, never treat this as authentication.
    if(page==='login'){
        let selected='customer';
        $$('[data-role-choice]').forEach(b=>b.onclick=()=>{
            selected=b.dataset.roleChoice;
            $$('[data-role-choice]').forEach(c=>c.classList.toggle('active', b===c));
            $('#loginButton').textContent=`Masuk sebagai ${selected==='admin'?'Admin':'Pelanggan'} →`
        });
        $('#loginForm').onsubmit=e=>{
            e.preventDefault();
            const email=$('#loginEmail').value.trim().toLowerCase();
            if(!email||!$('#loginPassword').value)return;
            sessionStorage.setItem(SESSION, JSON.stringify({
                email, role:selected
            }));
            $('#loginPassword').value='';
            location.href=selected==='admin'?'/admin/dashboard':'/customer/home'
        };
        return;
    }
    if(!account||account.role!==role){
        location.replace('/login');
        return
    }
    $$('[data-user]').forEach(x=>x.textContent=account.email);
    $('#logoutBtn').onclick=()=>{
        sessionStorage.removeItem(SESSION);
        location.href='/login'
    };
    $('#menuBtn').onclick=()=>$('#mobileNav').classList.toggle('open');
    navCount();
    document.addEventListener('click', e=>{
        let el=e.target.closest('[data-add],[data-remove],[data-qty],[data-invoice],[data-edit],[data-delete],[data-confirm],[data-detail-order]');
        if(!el)return;
        if(el.dataset.add){
            add(el.dataset.add);
            return
        }
        if(el.dataset.remove){
            remove(el.dataset.remove);
            return
        }
        if(el.dataset.qty){
            update(el.dataset.qty, Number(el.dataset.delta));
            return
        }
        if(el.dataset.invoice){
            const o=state.orders.find(o=>o.id===el.dataset.invoice&&o.customer===account.email&&o.status==='Selesai');
            if(!o)return;
            $('#invoiceContent').innerHTML=invoiceHtml(o);
            $('#invoiceDialog').showModal();
            return
        }
        if(el.dataset.edit){
            const p=product(el.dataset.edit);
            if(!p)return;
            $('#editProductId').value=p.id;
            $('#adminName').value=p.name;
            $('#adminPrice').value=p.price;
            $('#adminStock').value=p.stock;
            $('#adminCategory').value=p.category;
            $('#adminUnit').value=p.unit;
            $('#adminDesc').value=p.desc;
            $('#adminImage').value=p.image?.startsWith('http')?p.image:'';
            $('#productFormTitle').textContent='Edit Produk';
            $('#submitProduct').textContent='Simpan Perubahan';
            $('#productForm').scrollIntoView({
                behavior:'smooth'
            });
            return
        }
        if(el.dataset.delete){
            if(!confirm('Hapus produk ini dari katalog?'))return;
            state.products=state.products.filter(p=>p.id!==Number(el.dataset.delete));
            save();
            renderAdminProducts();
            toast('Produk dihapus');
            return
        }
        if(el.dataset.confirm){
            const o=state.orders.find(x=>x.id===el.dataset.confirm);
            if(!o||o.status!=='Menunggu Konfirmasi')return;
            o.status='Selesai';
            save();
            renderTransactions();
            toast('Pesanan dikonfirmasi. Invoice pelanggan tersedia.');
            return
        }
        if(el.dataset.detailOrder){
            const o=state.orders.find(x=>x.id===el.dataset.detailOrder);
            if(!o)return;
            $('#transactionContent').innerHTML=invoiceHtml(o);
            $('#transactionDialog').showModal();
            return
        }
    });
    switch(page){
        case 'home':renderHome();
        break;
        case 'detail':renderDetail();
        break;
        case 'cart':renderCart();
        break;
        case 'checkout':renderCheckout();
        break;
        case 'history':renderHistory();
        break;
        case 'dashboard':renderDashboard();
        break;
        case 'products':renderAdminProducts();
        $('#cancelEdit').onclick=resetForm;
        $('#productForm').onsubmit=e=>{
            e.preventDefault();
            const id=Number($('#editProductId').value), name=$('#adminName').value.trim(), price=Number($('#adminPrice').value), stock=Number($('#adminStock').value), category=$('#adminCategory').value, unit=$('#adminUnit').value.trim(), desc=$('#adminDesc').value.trim(), img=$('#adminImage').value.trim();
            if(!name||!unit||!desc||!(price>0)||!Number.isInteger(stock)||stock<0)return toast('Periksa data produk');
            if(id){
                const p=product(id);
                if(!p)return;
                Object.assign(p, {
                    name, price, stock, category, unit, desc, ...(img?{
                        image:img
                    }:{
                    })
                })
            }
            else{
                state.products.push({
                    id:Date.now(), name, price, stock, category, unit, desc, image:img||'/images/product-1.svg', fallback:'/images/product-1.svg'
                })
            }
            save();
            resetForm();
            renderAdminProducts();
            toast('Produk disimpan')
        };
        break;
        case 'transactions':renderTransactions();
        $('#transactionFilter').onchange=renderTransactions;
        break;
    }
})();
