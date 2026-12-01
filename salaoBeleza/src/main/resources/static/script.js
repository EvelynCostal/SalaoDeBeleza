const form = document.getElementById('formAgendamento');
const mensagem = document.getElementById('mensagem');
const menuToggle = document.querySelector('.menu-toggle');
const navMenu = document.querySelector('nav ul');

function formatarDataBr(dataIso) {
    if (!dataIso || !dataIso.includes('-')) return dataIso || '';
    const [ano, mes, dia] = dataIso.split('-');
    return `${dia}/${mes}/${ano}`;
}

if (form) {
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const horaValor = document.getElementById('hora').value;
        const horaFormatada = horaValor
            ? (horaValor.length === 5 ? `${horaValor}:00` : horaValor)
            : '';

        const dados = {
            nome: document.getElementById('nome').value.trim(),
            servico: document.getElementById('servico').value,
            data: document.getElementById('data').value,
            hora: horaFormatada
        };

        try {
            const resposta = await fetch('/api/agendamentos', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(dados)
            });

            const textoResposta = await resposta.text();

            if (resposta.ok) {
                let salvo = null;
                try {
                    salvo = JSON.parse(textoResposta);
                } catch {
                    salvo = null;
                }

                if (mensagem) {
                    mensagem.style.color = 'green';
                    if (salvo && salvo.nome) {
                        const dataBr = formatarDataBr(salvo.data || dados.data);
                        const horaCurta = String(salvo.hora || dados.hora).slice(0, 5);
                        mensagem.textContent = `Agendamento confirmado para ${salvo.nome} (${salvo.servico || dados.servico}) em ${dataBr} às ${horaCurta}!`;
                    } else {
                        mensagem.textContent = 'Agendamento confirmado com sucesso!';
                    }
                }
                form.reset();
            } else if (mensagem) {
                mensagem.style.color = 'red';
                mensagem.textContent = textoResposta || 'Não foi possível realizar o agendamento.';
            }
        } catch (error) {
            if (mensagem) {
                mensagem.style.color = 'red';
                mensagem.textContent = 'Erro ao conectar com o servidor.';
            }
            console.error('Erro:', error);
        }
    });
}

if (menuToggle && navMenu) {
    menuToggle.addEventListener('click', () => {
        const aberto = navMenu.classList.toggle('aberto');
        menuToggle.classList.toggle('ativo', aberto);
        menuToggle.setAttribute('aria-expanded', aberto);
        menuToggle.setAttribute('aria-label', aberto ? 'Fechar menu' : 'Abrir menu');
    });

    navMenu.querySelectorAll('a').forEach((link) => {
        link.addEventListener('click', () => {
            navMenu.classList.remove('aberto');
            menuToggle.classList.remove('ativo');
            menuToggle.setAttribute('aria-expanded', 'false');
            menuToggle.setAttribute('aria-label', 'Abrir menu');
        });
    });
}