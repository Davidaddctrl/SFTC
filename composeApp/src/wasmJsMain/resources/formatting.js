function formatN(number) {
    return number.toFixed(2);
}

function formatGBP(number) {
    return new Intl.NumberFormat('en-GB', {
        style: 'currency',
        currency: 'GBP'
    }).format(number);
}
