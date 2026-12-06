/* Wrapper tipis di atas fetch: error dari backend selalu punya { error: "..." }. */
(function () {
    async function request(path, options) {
        let response;
        try {
            response = await fetch(path, options);
        } catch (networkError) {
            throw new Error('Tidak bisa menghubungi server. Pastikan aplikasi Spring Boot masih berjalan.');
        }

        const contentType = response.headers.get('content-type') || '';
        const body = contentType.includes('application/json') ? await response.json() : null;

        if (!response.ok) {
            const message = (body && body.error) ? body.error : 'Permintaan gagal (HTTP ' + response.status + ').';
            throw new Error(message);
        }
        return body;
    }

    window.API = {
        menus: function () {
            return request('/api/menus');
        },
        simulate: function (menu, payload) {
            return request('/api/simulate/' + encodeURIComponent(menu), {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
        }
    };
})();
