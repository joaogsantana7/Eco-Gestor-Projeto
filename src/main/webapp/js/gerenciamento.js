/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener("DOMContentLoaded", function () {
    const codigoBarrasInput = document.getElementById("codigoBarras");
    const nomeProdutoInput = document.getElementById("nomeProduto");
    const movimentacaoSelect = document.getElementById("movimentacao");
    const quantidadeInput = document.getElementById("quantidade");
    const form = document.getElementById("formModificarProduto");
    const mensagemProduto = document.getElementById("mensagemProduto");

    const cardCodigoBarras = document.getElementById("cardCodigoBarras");
    const cardNomeProduto = document.getElementById("cardNomeProduto");
    const cardQuantidade = document.getElementById("cardQuantidade");
    const cardLocalArmazenamento = document.getElementById("cardLocalArmazenamento");

    const cardEntrada = document.getElementById("cardEntrada");
    const cardSaida = document.getElementById("cardSaida");
    const cardTotal = document.getElementById("cardTotal");

    let totalEntrada = 0;
    let totalSaida = 0;

    async function carregarResumo() {
        try {
            const response = await fetch("../api/resumo");
            const resumo = await response.json();

            cardTotal.textContent = resumo.total;
        } catch (erro) {
            console.error("Erro ao carregar resumo do estoque", erro);
        }
    }

    function atualizarCardMovimentacao(movimentacao, quantidadeMovimentada) {
        const quantidade = parseInt(quantidadeMovimentada, 10) || 0;

        if (movimentacao === "entrada") {
            totalEntrada += quantidade;
        } else if (movimentacao === "saida") {
            totalSaida += quantidade;
        }

        cardEntrada.textContent = totalEntrada;
        cardSaida.textContent = totalSaida;
    }

    carregarResumo();

    const corpoTabela = document.getElementById("corpoTabela");

    async function carregarTabela() {
        try {
            const response = await fetch("../api/estoque");
            const produtos = await response.json();

            corpoTabela.innerHTML = "";

            produtos.forEach(produto => {
                const linha = `
                    <tr class="linha-item">
                        <td>${produto.codigoBarras}</td>
                        <td>${produto.nomeProduto}</td>
                        <td>${produto.fabricante}</td>
                        <td>${produto.marca}</td>
                        <td>${produto.quantidade}</td>
                        <td>${produto.valor}</td>
                        <td>${produto.total}</td>
                        <td>${produto.localArmazenamento || "-"}</td>
                    </tr>
                `;
                corpoTabela.innerHTML += linha;
            });
        } catch (erro) {
            console.error("Erro ao carregar tabela de produtos", erro);
        }
    }

    carregarTabela();

    function limparCard() {
        cardCodigoBarras.textContent = "-";
        cardNomeProduto.textContent = "-";
        cardQuantidade.textContent = "-";
        cardLocalArmazenamento.textContent = "-";
    }

    function atualizarCard(produto) {
        cardCodigoBarras.textContent = produto.codigoBarras;
        cardNomeProduto.textContent = produto.nomeProduto;
        cardQuantidade.textContent = produto.quantidade;
        cardLocalArmazenamento.textContent = produto.localArmazenamento || "-";
    }

    function preencherFormulario(produto) {
        nomeProdutoInput.value = produto.nomeProduto;
        quantidadeInput.value = "";

        if (produto.status === "entrada" || produto.status === "saida") {
            movimentacaoSelect.value = produto.status;
        } else {
            movimentacaoSelect.value = "";
        }
    }

    async function buscarProduto() {
        const codigoBarras = codigoBarrasInput.value.trim();

        if (codigoBarras === "") {
            limparCard();
            mensagemProduto.textContent = "";
            return;
        }

        try {
            const response = await fetch(`../api/produto?codigoBarras=${encodeURIComponent(codigoBarras)}`);

            if (response.status === 404) {
                limparCard();
                nomeProdutoInput.value = "";
                movimentacaoSelect.value = "";
                quantidadeInput.value = "";
                mensagemProduto.textContent = "Produto não encontrado.";
                return;
            }

            if (!response.ok) {
                mensagemProduto.textContent = "Erro ao buscar o produto.";
                return;
            }

            const produto = await response.json();
            mensagemProduto.textContent = "";
            atualizarCard(produto);
            preencherFormulario(produto);
        } catch (erro) {
            console.error("Erro ao buscar produto", erro);
            mensagemProduto.textContent = "Erro ao buscar o produto.";
        }
    }

    codigoBarrasInput.addEventListener("blur", buscarProduto);
    codigoBarrasInput.addEventListener("change", buscarProduto);

    form.addEventListener("submit", async function (evento) {
        evento.preventDefault();

        const codigoBarras = codigoBarrasInput.value.trim();
        const movimentacao = movimentacaoSelect.value;
        const quantidade = quantidadeInput.value;

        if (codigoBarras === "") {
            mensagemProduto.textContent = "Informe o código de barras do produto.";
            return;
        }

        try {
            const params = new URLSearchParams();
            params.append("codigoBarras", codigoBarras);
            params.append("movimentacao", movimentacao);
            params.append("quantidade", quantidade);

            const response = await fetch("../api/produto", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: params.toString()
            });

            if (response.status === 404) {
                mensagemProduto.textContent = "Produto não encontrado.";
                return;
            }

            if (!response.ok) {
                mensagemProduto.textContent = "Não foi possível atualizar o produto.";
                return;
            }

            const produtoAtualizado = await response.json();
            atualizarCard(produtoAtualizado);
            preencherFormulario(produtoAtualizado);
            atualizarCardMovimentacao(movimentacao, quantidade);
            await carregarResumo();
            await carregarTabela();
            mensagemProduto.textContent = "Produto atualizado com sucesso!";
        } catch (erro) {
            console.error("Erro ao atualizar produto", erro);
            mensagemProduto.textContent = "Erro ao atualizar o produto.";
        }
    });
});
