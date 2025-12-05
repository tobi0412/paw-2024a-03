// Debug script to test the sales API endpoint
// Run this in the browser console while logged in as a chef

async function debugSales() {
    // Get current user info
    const user = JSON.parse(localStorage.getItem('user'));
    const token = localStorage.getItem('accessToken');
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

        try {
            const url = `http://localhost:8081/api/chefs/${chefId}/sales?status=${status.id}&page=1&size=10`;

            const response = await fetch(url, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
            } else {
                const errorText = await response.text();
                console.error('❌ Error:', errorText);
            }
        } catch (error) {
            console.error('❌ Exception:', error);
        }
    }
}

// Run the debug function
debugSales();
