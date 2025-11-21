// Debug script to test the sales API endpoint
// Run this in the browser console while logged in as a chef

async function debugSales() {
    console.log('=== DEBUGGING SALES API ===');

    // Get current user info
    const user = JSON.parse(localStorage.getItem('user'));
    const token = localStorage.getItem('accessToken');

    console.log('Current user:', user);
    console.log('Has token:', !!token);
    console.log('Chef ID:', user?.id || user?.chefId);

    if (!user || !token) {
        console.error('❌ Not logged in!');
        return;
    }

    const chefId = user.id || user.chefId;
    if (!chefId) {
        console.error('❌ No chef ID found!');
        return;
    }

    // Test each status endpoint
    const statuses = [
        { id: 1, label: 'Por confirmar' },
        { id: 2, label: 'Pendiente de pago' },
        { id: 3, label: 'Pagos recibidos' },
        { id: 4, label: 'Rechazados' },
        { id: 5, label: 'Listo para entrega' }
    ];

    for (const status of statuses) {
        console.log(`\n--- Testing status ${status.id}: ${status.label} ---`);

        try {
            const url = `http://localhost:8081/api/chefs/${chefId}/sales?status=${status.id}&page=1&size=10`;
            console.log('URL:', url);

            const response = await fetch(url, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            console.log('Status:', response.status, response.statusText);
            console.log('Headers:', {
                'X-Total-Count': response.headers.get('X-Total-Count'),
                'X-Total-Pages': response.headers.get('X-Total-Pages'),
                'X-Current-Page': response.headers.get('X-Current-Page')
            });

            if (response.ok) {
                const data = await response.json();
                console.log('✅ Success! Orders:', data.length);
                if (data.length > 0) {
                    console.log('First order:', data[0]);
                } else {
                    console.log('⚠️ No orders found for this status');
                }
            } else {
                const errorText = await response.text();
                console.error('❌ Error:', errorText);
            }
        } catch (error) {
            console.error('❌ Exception:', error);
        }
    }

    console.log('\n=== DEBUG COMPLETE ===');
}

// Run the debug function
debugSales();
