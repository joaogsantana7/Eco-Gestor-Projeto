
document.addEventListener("DOMContentLoaded", function () {
    const quantidadeInput = document.getElementById("quantidade");
    const valorInput = document.getElementById("valor");
    const totalInput = document.getElementById("total");

    function calcular() {
        const quantidade = parseFloat(quantidadeInput.value) || 0;
        const valor = parseFloat(valorInput.value) || 0;
        totalInput.value = (quantidade * valor).toFixed(2);
    }

    quantidadeInput.addEventListener("input", calcular);
    valorInput.addEventListener("input", calcular);
});
