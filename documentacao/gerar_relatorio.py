from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (
    Image,
    KeepTogether,
    PageBreak,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont


BASE_DIR = Path(__file__).resolve().parent
OUTPUT = BASE_DIR / "Relatorio_Doma_Assistente.pdf"

# Preencha estes dois campos e execute novamente este arquivo antes da entrega.
ALUNO = "____________________________________________"
MATRICULA = "____________________________________________"
DATA = "24 de agosto de 2026"

arial = Path("C:/Windows/Fonts/arial.ttf")
arial_bold = Path("C:/Windows/Fonts/arialbd.ttf")
if arial.exists() and arial_bold.exists():
    pdfmetrics.registerFont(TTFont("DomaSans", str(arial)))
    pdfmetrics.registerFont(TTFont("DomaSans-Bold", str(arial_bold)))
    BODY_FONT = "DomaSans"
    BOLD_FONT = "DomaSans-Bold"
else:
    BODY_FONT = "Helvetica"
    BOLD_FONT = "Helvetica-Bold"

PAGE_WIDTH, PAGE_HEIGHT = A4
MARGIN = 1.8 * cm
NAVY = colors.HexColor("#08131F")
TEAL = colors.HexColor("#167D78")
LIGHT_TEAL = colors.HexColor("#DDF5F2")
ORANGE = colors.HexColor("#B75E15")
LIGHT_GRAY = colors.HexColor("#EEF2F5")
MID_GRAY = colors.HexColor("#536576")


def header_footer(canvas, document):
    canvas.saveState()
    canvas.setStrokeColor(colors.HexColor("#B8C8D5"))
    canvas.line(MARGIN, 1.35 * cm, PAGE_WIDTH - MARGIN, 1.35 * cm)
    canvas.setFont(BODY_FONT, 8)
    canvas.setFillColor(MID_GRAY)
    canvas.drawString(MARGIN, 0.9 * cm, "DGT2816 — Trabalho Prático")
    canvas.drawRightString(PAGE_WIDTH - MARGIN, 0.9 * cm, f"Página {document.page}")
    canvas.restoreState()


styles = getSampleStyleSheet()
styles.add(ParagraphStyle(
    name="DomaTitle", fontName=BOLD_FONT, fontSize=25, leading=30,
    textColor=NAVY, alignment=TA_CENTER, spaceAfter=12,
))
styles.add(ParagraphStyle(
    name="DomaSubtitle", fontName=BODY_FONT, fontSize=13, leading=18,
    textColor=TEAL, alignment=TA_CENTER, spaceAfter=14,
))
styles.add(ParagraphStyle(
    name="DomaHeading", fontName=BOLD_FONT, fontSize=16, leading=20,
    textColor=NAVY, spaceBefore=10, spaceAfter=8,
))
styles.add(ParagraphStyle(
    name="DomaHeading2", fontName=BOLD_FONT, fontSize=12, leading=15,
    textColor=TEAL, spaceBefore=8, spaceAfter=5,
))
styles.add(ParagraphStyle(
    name="DomaBody", fontName=BODY_FONT, fontSize=10.2, leading=15,
    textColor=colors.HexColor("#243746"), alignment=TA_LEFT, spaceAfter=7,
))
styles.add(ParagraphStyle(
    name="DomaSmall", fontName=BODY_FONT, fontSize=8.5, leading=12,
    textColor=MID_GRAY, alignment=TA_CENTER, spaceAfter=7,
))
styles.add(ParagraphStyle(
    name="DomaBullet", fontName=BODY_FONT, fontSize=10, leading=14,
    textColor=colors.HexColor("#243746"), leftIndent=14, firstLineIndent=-8, spaceAfter=4,
))


def p(text, style="DomaBody"):
    return Paragraph(text, styles[style])


def bullet(text):
    return p(f"• {text}", "DomaBullet")


def screenshot(filename, caption):
    path = BASE_DIR / "capturas" / filename
    img = Image(str(path), width=8.5 * cm, height=8.5 * cm)
    return KeepTogether([
        Table([[img]], style=TableStyle([
            ("BOX", (0, 0), (-1, -1), 0.7, colors.HexColor("#8BA5B5")),
            ("BACKGROUND", (0, 0), (-1, -1), colors.black),
            ("LEFTPADDING", (0, 0), (-1, -1), 0),
            ("RIGHTPADDING", (0, 0), (-1, -1), 0),
            ("TOPPADDING", (0, 0), (-1, -1), 0),
            ("BOTTOMPADDING", (0, 0), (-1, -1), 0),
        ])),
        Spacer(1, 0.15 * cm),
        p(caption, "DomaSmall"),
    ])


doc = SimpleDocTemplate(
    str(OUTPUT), pagesize=A4,
    leftMargin=MARGIN, rightMargin=MARGIN,
    topMargin=1.7 * cm, bottomMargin=1.7 * cm,
    title="Doma Assistente — Trabalho Prático DGT2816",
    author="Aluno(a) — preencher identificação",
)

story = []

# Capa
story += [
    Spacer(1, 2.5 * cm),
    p("TRABALHO PRÁTICO", "DomaSubtitle"),
    p("Doma Assistente", "DomaTitle"),
    p("Aplicativo Wear OS de assistência, comunicação e segurança acessível", "DomaSubtitle"),
    Spacer(1, 1.2 * cm),
    Table([
        [p("Disciplina", "DomaHeading2"), p("DGT2816 — Interação com sensores de smartphones e wearables")],
        [p("Aluno(a)", "DomaHeading2"), p(ALUNO)],
        [p("Matrícula", "DomaHeading2"), p(MATRICULA)],
        [p("Data", "DomaHeading2"), p(DATA)],
        [p("Repositório", "DomaHeading2"), p('<link href="https://github.com/Pesqueir0/Trabalho-Pratico-DGT2816">github.com/Pesqueir0/Trabalho-Pratico-DGT2816</link>')],
    ], colWidths=[3.2 * cm, 11.5 * cm], style=TableStyle([
        ("BACKGROUND", (0, 0), (0, -1), LIGHT_TEAL),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#B8C8D5")),
        ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
        ("LEFTPADDING", (0, 0), (-1, -1), 8),
        ("RIGHTPADDING", (0, 0), (-1, -1), 8),
        ("TOPPADDING", (0, 0), (-1, -1), 8),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
    ])),
    Spacer(1, 2.2 * cm),
    p("Projeto nativo Android em Java 17 • Wear OS API mínima 30", "DomaSmall"),
    PageBreak(),
]

# Introdução e objetivos
story += [
    p("1. Contextualização", "DomaHeading"),
    p("A empresa fictícia Doma precisa melhorar a eficiência e a comunicação interna, especialmente para funcionários com necessidades especiais. O aplicativo Doma Assistente foi desenvolvido para Wear OS com foco em acessibilidade: informações são apresentadas visualmente e também por áudio, e as principais ações podem ser iniciadas por voz."),
    p("A solução utiliza recursos nativos do Android para identificar saídas de áudio, acompanhar conexões de dispositivos, sintetizar fala, reconhecer comandos, vibrar em alertas e acessar notificações somente após autorização explícita do usuário."),
    p("2. Objetivos atendidos", "DomaHeading"),
    bullet("Criar um aplicativo executável em Wear OS, com API mínima 30, compatível com o Android Studio."),
    bullet("Detectar o alto-falante integrado e dispositivos Bluetooth A2DP, SCO ou BLE."),
    bullet("Reagir dinamicamente à conexão e à remoção de saídas de áudio."),
    bullet("Abrir diretamente as configurações Bluetooth para facilitar o pareamento."),
    bullet("Ler mensagens e notificações em voz alta em português."),
    bullet("Responder a comandos de voz e fornecer instruções e alertas de segurança por áudio."),
    bullet("Apresentar interface de alto contraste adequada a telas pequenas e redondas."),
    p("3. Tecnologias e configuração", "DomaHeading"),
]

tech_data = [
    [p("Item", "DomaHeading2"), p("Configuração", "DomaHeading2")],
    [p("Linguagem"), p("Java 17")],
    [p("Plataforma"), p("Android nativo / Wear OS")],
    [p("SDK mínimo"), p("API 30 — Android 11 / Wear OS 3")],
    [p("SDK de compilação"), p("API 36")],
    [p("Build"), p("Gradle 9.5 e Android Gradle Plugin 9.3.2")],
    [p("Pacote"), p("br.com.doma.assistente")],
]
story += [
    Table(tech_data, colWidths=[4.4 * cm, 10.3 * cm], repeatRows=1, style=TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#C7D3DC")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, LIGHT_GRAY]),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ])),
    PageBreak(),
]

# Arquitetura
story += [
    p("4. Arquitetura da solução", "DomaHeading"),
    p("O projeto foi dividido em componentes pequenos para separar interface, áudio, reconhecimento de comandos e notificações."),
]

architecture = [
    [p("Componente", "DomaHeading2"), p("Responsabilidade", "DomaHeading2")],
    [p("UnlockActivity"), p("Apresenta a tela de entrada com a foto personalizada do cachorro e libera o acesso ao assistente após a ação do usuário.")],
    [p("MainActivity"), p("Exibe a interface, solicita a permissão do microfone e coordena mensagens, alertas, comandos e atalhos de configuração.")],
    [p("AudioHelper"), p("Usa AudioManager.getDevices() para enumerar saídas e AudioDeviceCallback para detectar mudanças em tempo real.")],
    [p("SpeechHelper"), p("Inicializa TextToSpeech em português do Brasil e controla a fila de falas.")],
    [p("CommandInterpreter"), p("Normaliza o texto reconhecido e o converte em ações seguras e determinísticas.")],
    [p("DomaNotificationListenerService"), p("Obtém título e conteúdo das notificações autorizadas e os lê somente quando o recurso está ativado.")],
]
story += [
    Table(architecture, colWidths=[4.4 * cm, 10.3 * cm], repeatRows=1, style=TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#C7D3DC")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, LIGHT_GRAY]),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ])),
    p("5. Permissões e privacidade", "DomaHeading"),
    bullet("BODY_SENSORS e WAKE_LOCK foram declaradas conforme solicitado pelo roteiro. O wake lock é mantido por no máximo cinco segundos durante um alerta."),
    bullet("RECORD_AUDIO é solicitada em tempo de execução somente quando o usuário inicia um comando de voz."),
    bullet("VIBRATE permite reforçar o alerta de segurança de forma tátil."),
    bullet("BLUETOOTH_CONNECT dá suporte ao cenário de dispositivos Bluetooth nas versões atuais do Android."),
    bullet("A leitura de notificações começa desativada. Ela exige ativação no app e autorização separada nas configurações do sistema."),
    p("O aplicativo não solicita acesso à internet e não envia mensagens, áudio ou notificações para servidores externos."),
    PageBreak(),
]

# Funcionalidades e fluxo
story += [
    p("6. Fluxo de uso", "DomaHeading"),
    p("Ao iniciar, o aplicativo apresenta uma tela de entrada com a foto personalizada do cachorro. O usuário toca na foto ou no botão Desbloquear para acessar o Doma Assistente. Em seguida, o aplicativo enumera as saídas de áudio disponíveis e mostra o estado do alto-falante e do Bluetooth. O usuário pode ouvir a mensagem armazenada, ditar uma nova mensagem, reproduzir instruções, disparar um alerta ou abrir as configurações Bluetooth."),
    p("Comandos reconhecidos", "DomaHeading2"),
    bullet("“Ler mensagem” ou “ouvir mensagem”: reproduz a mensagem atual."),
    bullet("“Ditar mensagem reunião às quinze horas”: salva e lê a nova mensagem."),
    bullet("“Alerta”, “emergência” ou “perigo”: vibra e reproduz o protocolo de segurança."),
    bullet("“Instruções” ou “ajuda”: explica como operar o aplicativo."),
    bullet("“Bluetooth”: abre as configurações de conexão."),
    bullet("“Ativar notificações” ou “desativar notificações”: altera a leitura automática."),
    p("Tratamento de limitações", "DomaHeading2"),
    p("Caso o relógio não tenha reconhecedor de fala, voz em português ou saída de áudio, o aplicativo informa a indisponibilidade e permanece utilizável pelas opções visuais. Esse tratamento é importante porque os recursos variam entre emuladores e modelos de relógio."),
    p("7. Interface e acessibilidade", "DomaHeading"),
    p("A tela de entrada usa a foto personalizada do cachorro com uma camada escura em degradê, preservando a imagem e a legibilidade do botão. Após o desbloqueio, a tela funcional utiliza fundo sólido, texto claro, verde para estados disponíveis e vermelho para indisponíveis. Os botões têm altura de 48 dp e formato arredondado. O alerta utiliza cor laranja para se diferenciar das ações comuns. O conteúdo usa margens seguras e área rolável para evitar cortes em telas redondas."),
    PageBreak(),
]

# Capturas reais
story += [
    p("8. Evidências de execução", "DomaHeading"),
    p("As capturas abaixo foram obtidas após instalar o APK em um emulador Wear OS Small Round, Wear OS 3/API 30. Elas registram a validação funcional realizada durante o desenvolvimento. Na versão final, a foto foi movida para uma tela de entrada própria e a tela funcional passou a usar fundo sólido e margens seguras."),
    screenshot("tela-principal.png", "Figura 1 — Tela inicial com detecção do alto-falante e estado do Bluetooth."),
    Spacer(1, 0.35 * cm),
    screenshot("seguranca.png", "Figura 2 — Mensagem, comando de voz e acesso ao alerta de segurança."),
    PageBreak(),
    p("8. Evidências de execução (continuação)", "DomaHeading"),
    screenshot("recursos.png", "Figura 3 — Ações de segurança, instruções faladas e conexão Bluetooth."),
    Spacer(1, 0.35 * cm),
    screenshot("acoes.png", "Figura 4 — Controles de acesso e leitura automática de notificações."),
    PageBreak(),
]

# Testes e conclusão
story += [
    p("9. Verificação técnica", "DomaHeading"),
    p("Foram executadas verificações proporcionais ao escopo do trabalho:"),
]

tests = [
    [p("Verificação", "DomaHeading2"), p("Resultado", "DomaHeading2")],
    [p("Gradle assembleDebug"), p("Concluído com sucesso; APK de depuração gerado.")],
    [p("Android Lint"), p("Concluído sem erros bloqueantes.")],
    [p("Instalação via ADB"), p("APK instalado com sucesso no emulador Wear OS 3/API 30.")],
    [p("Inicialização"), p("Fluxo configurado com UnlockActivity como tela inicial e navegação explícita para MainActivity.")],
    [p("Renderização"), p("Interface rolável exibida corretamente no perfil Small Round.")],
]
story += [
    Table(tests, colWidths=[5.0 * cm, 9.7 * cm], repeatRows=1, style=TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#C7D3DC")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, LIGHT_GRAY]),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ])),
    p("10. Conclusão", "DomaHeading"),
    p("O Doma Assistente cumpre a proposta de criar uma solução inclusiva para Wear OS. A tela de entrada personalizada torna o acesso mais claro, enquanto a combinação de feedback visual, voz e vibração reduz a dependência de um único sentido e permite que mensagens, instruções e alertas sejam recebidos no pulso. A detecção dinâmica de áudio e os atalhos de configuração tornam a solução adequada tanto a alto-falantes integrados quanto a fones Bluetooth."),
    p("O projeto está organizado para abertura direta no Android Studio, inclui o Gradle Wrapper e está publicado com este documento em um repositório Git público: github.com/Pesqueir0/Trabalho-Pratico-DGT2816."),
    p("11. Referências técnicas", "DomaHeading"),
    bullet("Android Developers — AudioDeviceInfo: developer.android.com/reference/android/media/AudioDeviceInfo"),
    bullet("Android Developers — AudioManager: developer.android.com/reference/android/media/AudioManager"),
    bullet("Android Developers — TextToSpeech: developer.android.com/reference/android/speech/tts/TextToSpeech"),
    bullet("Android Developers — RecognizerIntent: developer.android.com/reference/android/speech/RecognizerIntent"),
    bullet("Android Developers — NotificationListenerService: developer.android.com/reference/android/service/notification/NotificationListenerService"),
    bullet("Android Developers — Wear OS: developer.android.com/training/wearables"),
]

doc.build(story, onFirstPage=header_footer, onLaterPages=header_footer)
print(OUTPUT)
