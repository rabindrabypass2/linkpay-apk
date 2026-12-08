(async function () {
    if (!document.body || window.__rb_bypass_running) return;
    if (/mediafire\.com/i.test(location.hostname)) {
        try {
            if (window.AndroidBridge && typeof window.AndroidBridge.onDestinationDetected === 'function') {
                window.AndroidBridge.onDestinationDetected(location.href);
            }
        } catch (e) {}
        return;
    }
    window.__rb_bypass_running = true;
    window.open = function () { return null; };

    var ov = document.getElementById('rb-ov');
    if (!ov) {
        ov = document.createElement('div');
        ov.id = 'rb-ov';
        ov.style.cssText = 'position:fixed;inset:0;background:rgba(10,10,14,0.96);color:#fff;z-index:2147483647;display:flex;flex-direction:column;align-items:center;justify-content:center;font-family:sans-serif;text-align:center;padding:20px';
        ov.innerHTML = '<div style="font-size:24px;font-weight:900;letter-spacing:2px;color:#ff1e1e;text-shadow:0 0 12px rgba(255,30,30,0.7);margin-bottom:10px">RABINDRA AUTO BYPASS</div><div id="rb-st" style="font-size:15px;color:#e5e7eb">Starting...</div>';
        document.body.appendChild(ov);
    }

    function st(t) {
        var s = document.getElementById('rb-st');
        if (s) s.textContent = t;
        try {
            if (window.AndroidBridge && typeof window.AndroidBridge.onStatusUpdate === 'function') {
                window.AndroidBridge.onStatusUpdate(t);
            }
        } catch (e) {}
    }

    var bad = /arwf\.org|bicea\.org|mamshirt\.com|boroka\.org|mhthemes\.com|googleapis\.com|gmpg\.org|s\.w\.org|cloudflareinsights|earn\.urlspay\.com/i;
    var navBad = /^https?:\/\/(www\.)?urlspay\.com\/?(payout-rates|blog|auth\/signin|auth\/signup)?\/?$/i;

    function findForm(d) {
        var f = d.querySelector('form[name="rtg"]');
        if (!f) {
            var b = d.getElementById('tp-snp2');
            if (b) f = b.closest('form');
        }
        if (!f) {
            var h = d.querySelector('input[name^="link"]');
            if (h) f = h.closest('form');
        }
        if (!f) {
            var all = d.querySelectorAll('form');
            for (var i = 0; i < all.length; i++) {
                var x = all[i];
                if (x.id !== 'commentform' && x.getAttribute('role') !== 'search' && (x.method || '').toLowerCase() === 'post' && x.querySelector('input[type="hidden"]')) {
                    f = x;
                    break;
                }
            }
        }
        return f;
    }

    function findLink(d) {
        var mr = d.querySelector('meta[http-equiv="refresh" i]');
        if (mr) {
            var rm = (mr.getAttribute('content') || '').match(/url\s*=\s*['"]?(https?:\/\/[^'">\s]+)/i);
            if (rm && !bad.test(rm[1])) return rm[1];
        }
        var sels = ['#wpsafe-link a[href]', 'a#tp-snp2[href]', 'a.get-link[href]', '.wpsafe-bottom a[href]', '.btn-container a[href]', 'a[href*="urlspay.com/"]'];
        for (var i = 0; i < sels.length; i++) {
            var els = d.querySelectorAll(sels[i]);
            for (var j = 0; j < els.length; j++) {
                var u = els[j].getAttribute('href') || '';
                if (/^https?:\/\//i.test(u) && !bad.test(u) && !navBad.test(u)) return u;
            }
        }
        var btns = d.querySelectorAll('#tp-snp2[onclick],#wpsafe-link [onclick],.btn-container [onclick]');
        for (var k = 0; k < btns.length; k++) {
            var m = (btns[k].getAttribute('onclick') || '').match(/https?:\/\/[^'"\s)]+/i);
            if (m && !bad.test(m[0]) && !navBad.test(m[0])) return m[0];
        }
        var scs = d.querySelectorAll('script');
        for (var s = 0; s < scs.length; s++) {
            var txt = scs[s].textContent || '';
            var ms = txt.match(/location(?:\.href\s*=|\.replace\()\s*['"](https?:\/\/[^'"]+)['"]/i) || txt.match(/window\.open\(\s*['"](https?:\/\/[^'"]+)['"]/i);
            if (ms && !bad.test(ms[1]) && !navBad.test(ms[1])) return ms[1];
        }
        return null;
    }

    function postGo(act, ents) {
        var nf = document.createElement('form');
        nf.method = 'POST';
        nf.action = act;
        nf.style.display = 'none';
        for (var i = 0; i < ents.length; i++) {
            var inp = document.createElement('input');
            inp.type = 'hidden';
            inp.name = ents[i][0];
            inp.value = ents[i][1];
            nf.appendChild(inp);
        }
        document.body.appendChild(nf);
        HTMLFormElement.prototype.submit.call(nf);
    }

    var doc = document, curUrl = location.href, seen = {}, lastAct = null, lastEnts = null;
    for (var step = 1; step <= 12; step++) {
        var f = findForm(doc);
        if (!f) {
            var fl = findLink(doc);
            if (fl) {
                st('Link Found! Redirecting...');
                location.href = fl;
                return;
            }
            if (lastAct && lastEnts) {
                st('Opening Final Page...');
                postGo(lastAct, lastEnts);
                return;
            }
            st('Kono safelink step pawa jayni!');
            setTimeout(function () {
                if (ov) ov.remove();
                window.__rb_bypass_running = false;
            }, 2500);
            return;
        }
        var rawAct = f.getAttribute('action') || '';
        var actUrl = rawAct ? new URL(rawAct, curUrl).href : curUrl;
        var inps = f.querySelectorAll('input[name],select[name],textarea[name]');
        var ents = [], p = new URLSearchParams();
        for (var i = 0; i < inps.length; i++) {
            var n = inps[i].name, v = inps[i].value || inps[i].getAttribute('value') || '';
            if (n) {
                ents.push([n, v]);
                p.append(n, v);
            }
        }
        var sig = actUrl + '|' + p.toString();
        if (seen[sig]) {
            st('Opening Final Page...');
            postGo(actUrl, ents);
            return;
        }
        seen[sig] = 1;
        lastAct = actUrl;
        lastEnts = ents;
        st('Skipping Step ' + step + ' (' + (ents[0] ? ents[0][0] : 'post') + ')...');
        if (new URL(actUrl).origin !== location.origin) {
            st('Redirecting...');
            postGo(actUrl, ents);
            return;
        }
        try {
            var isGoLink = f.id === 'go-link' || /\/links\/go(?:[/?#]|$)/i.test(actUrl);
            var fetchOpts = isGoLink
                ? {
                    method: 'POST',
                    body: p.toString(),
                    credentials: 'include',
                    redirect: 'follow',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8',
                        'X-Requested-With': 'XMLHttpRequest'
                    }
                }
                : { method: 'POST', body: p, credentials: 'include', redirect: 'follow' };
            var res = await fetch(actUrl, fetchOpts);
            var html = await res.text();
            if (isGoLink || (html && html.trim().charAt(0) === '{')) {
                try {
                    var j = JSON.parse(html);
                    if (j && j.url) {
                        st('Link Found! Opening...');
                        location.href = j.url;
                        return;
                    }
                    if (isGoLink && j && j.status === 'error') {
                        st('Waiting 6s for link...');
                        await new Promise(function (r) { setTimeout(r, 6000); });
                        var res2 = await fetch(actUrl, fetchOpts);
                        var html2 = await res2.text();
                        var j2 = JSON.parse(html2);
                        if (j2 && j2.url) {
                            st('Link Found! Opening...');
                            location.href = j2.url;
                            return;
                        }
                    }
                } catch (je) {}
            }
            curUrl = res.url || actUrl;
            doc = new DOMParser().parseFromString(html, 'text/html');
        } catch (e) {
            st('Redirecting...');
            postGo(actUrl, ents);
            return;
        }
    }
    if (lastAct && lastEnts) postGo(lastAct, lastEnts);
})();
