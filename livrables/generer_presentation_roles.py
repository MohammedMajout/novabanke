# -*- coding: utf-8 -*-
"""Présentation courte : flux utilisateurs et privilèges."""

from pathlib import Path

from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt

OUT = Path(__file__).resolve().parent / "Presentation_flux_et_privileges.pptx"

INK = "111827"
MUTED = "4B5563"
WHITE = "FFFFFF"
LIME = "C8F54A"
PAPER = "F3F4F6"


def rgb(value):
    return RGBColor.from_string(value)


def set_run(run, size, bold=False, color=INK):
    run.font.name = "Calibri"
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = rgb(color)


def add_bg(slide, color=PAPER):
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = rgb(color)


def add_text(slide, text, x, y, w, h, size=18, bold=False, color=INK, align=PP_ALIGN.LEFT):
    box = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.alignment = align
    run = p.add_run()
    run.text = text
    set_run(run, size, bold, color)
    return box


def add_lines(slide, lines, x, y, w, h, size=16, color=INK):
    box = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame
    tf.word_wrap = True
    for i, line in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.space_after = Pt(8)
        run = p.add_run()
        run.text = line
        set_run(run, size, False, color)
    return box


def title_bar(slide, title):
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(13.333), Inches(0.12))
    bar.fill.solid()
    bar.fill.fore_color.rgb = rgb(LIME)
    bar.line.fill.background()
    add_text(slide, title, 0.5, 0.28, 12.2, 0.5, 28, True)


def footer(slide, page, total):
    add_text(slide, "NovaBank  ·  Flux et privilèges", 0.45, 7.15, 8, 0.28, 12, False, "6B7280")
    add_text(slide, f"{page} / {total}", 11.3, 7.15, 1.5, 0.28, 12, False, "6B7280", PP_ALIGN.RIGHT)


def card(slide, x, y, w, h, title, body):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(x), Inches(y), Inches(w), Inches(h))
    shape.fill.solid()
    shape.fill.fore_color.rgb = rgb(WHITE)
    shape.line.color.rgb = rgb("E5E7EB")
    add_text(slide, title, x + 0.18, y + 0.14, w - 0.36, 0.36, 16, True)
    add_text(slide, body, x + 0.18, y + 0.52, w - 0.36, h - 0.66, 13, False, MUTED)


def build():
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank = prs.slide_layouts[6]
    slides = []

    def new(dark=False):
        slide = prs.slides.add_slide(blank)
        add_bg(slide, "111827" if dark else PAPER)
        slides.append(slide)
        return slide

    s = new(True)
    add_text(s, "NOVABANK", 0.7, 2.0, 12, 0.4, 16, True, LIME)
    add_text(s, "Flux des utilisateurs et privilèges", 0.7, 2.5, 12, 1.0, 36, True, WHITE)
    add_text(s, "Qui fait quoi, et ce que le serveur refuse", 0.7, 3.7, 11, 0.4, 18, False, "D1D5DB")

    s = new()
    title_bar(s, "Cinq rôles, cinq parcours")
    roles = [
        ("Client", "Profil, comptes, virements, relevés de ses comptes."),
        ("Conseiller", "KYC, dépôt, retrait, blocage et clôture."),
        ("Analyste risque", "Approbation ou refus d’un virement retenu."),
        ("Auditeur", "Lecture du journal et des virements."),
        ("Administrateur", "Utilisateurs, paramètres et relevés."),
    ]
    for i, (title, body) in enumerate(roles):
        card(s, 0.45 + (i % 5) * 2.55, 1.4, 2.4, 4.6, title, body)

    s = new()
    title_bar(s, "Flux du client")
    steps = [
        ("1", "Inscription", "Créer un accès client."),
        ("2", "Profil", "Identité, pièce, adresse. 18 ans minimum."),
        ("3", "Attente KYC", "Aucun compte tant que le dossier n’est pas validé."),
        ("4", "Comptes", "Compte courant ouvert à l’approbation. Épargne ensuite."),
        ("5", "Virement", "Numéro NB, confirmation, puis envoi au serveur."),
        ("6", "Suivi", "Mouvements, historique et relevé du compte."),
    ]
    for i, (num, title, body) in enumerate(steps):
        x = 0.45 + (i % 3) * 4.25
        y = 1.2 + (i // 3) * 2.8
        card(s, x, y, 4.0, 2.5, f"{num}  {title}", body)

    s = new()
    title_bar(s, "Flux du conseiller")
    add_lines(
        s,
        [
            "1.  Ouvrir la liste des clients et filtrer les dossiers en attente.",
            "2.  Lire la fiche : identité, pièce, adresse, statut KYC.",
            "3.  Approuver le KYC. Le compte courant est alors ouvert, à solde nul.",
            "4.  Ou refuser, avec un motif conservé sur le dossier.",
            "5.  Ouvrir un compte actif pour déposer, retirer, bloquer ou débloquer.",
            "6.  Clôturer seulement un compte dont le solde est à zéro.",
            "",
            "L’administrateur voit la fiche client. Les boutons de décision restent réservés au conseiller.",
        ],
        0.7,
        1.2,
        12,
        5.5,
        20,
    )

    s = new()
    title_bar(s, "Flux de l’analyste risque")
    add_lines(
        s,
        [
            "1.  Un virement dépasse 10 000 MAD, ou le même compte envoie plusieurs virements en 10 minutes.",
            "2.  Le serveur enregistre le virement en attente. Les soldes ne bougent pas.",
            "3.  L’analyste ouvre la revue et lit la référence, les comptes et le montant.",
            "4.  Approuver déplace l’argent, dans la même opération que le changement de statut.",
            "5.  Refuser exige un motif. Aucun mouvement n’est créé.",
            "",
            "L’administrateur et l’auditeur consultent la liste. Ils ne peuvent ni approuver ni refuser.",
        ],
        0.7,
        1.2,
        12,
        5.5,
        20,
    )

    s = new()
    title_bar(s, "Flux de l’auditeur et de l’administrateur")
    card(
        s,
        0.5,
        1.25,
        6.0,
        5.3,
        "Auditeur",
        "Il ouvre le journal d’audit et cherche par acteur, action, résultat et période. Il consulte aussi les virements. Il ne modifie ni le journal, ni un compte, ni une décision.",
    )
    card(
        s,
        6.8,
        1.25,
        6.0,
        5.3,
        "Administrateur",
        "Il crée les comptes du personnel, déverrouille un accès, modifie les plafonds et lance les relevés du mois. Il consulte les clients, l’audit et les virements. Il n’approuve pas le KYC et ne tranche pas un virement.",
    )

    s = new()
    title_bar(s, "Matrice des privilèges")
    rows = [
        ["Action", "Client", "Conseiller", "Risque", "Auditeur", "Admin"],
        ["Créer son profil et virer", "Oui", "—", "—", "—", "—"],
        ["Voir les clients", "—", "Oui", "—", "—", "Oui"],
        ["Approuver le KYC", "—", "Oui", "—", "—", "—"],
        ["Dépôt, retrait, blocage", "—", "Oui", "—", "—", "—"],
        ["Consulter les virements", "Les siens", "—", "Oui", "Oui", "Oui"],
        ["Approuver un virement", "—", "—", "Oui", "—", "—"],
        ["Lire le journal d’audit", "—", "—", "—", "Oui", "Oui"],
        ["Utilisateurs et paramètres", "—", "—", "—", "—", "Oui"],
        ["Lancer les relevés", "—", "—", "—", "—", "Oui"],
    ]
    table = s.shapes.add_table(len(rows), 6, Inches(0.4), Inches(1.15), Inches(12.5), Inches(5.6)).table
    widths = [3.3, 1.7, 1.9, 1.6, 1.8, 2.2]
    for i, width in enumerate(widths):
        table.columns[i].width = Inches(width)
    for r, row in enumerate(rows):
        for c, value in enumerate(row):
            cell = table.cell(r, c)
            cell.text = value
            for p in cell.text_frame.paragraphs:
                p.alignment = PP_ALIGN.CENTER if c else PP_ALIGN.LEFT
                for run in p.runs:
                    set_run(run, 12, r == 0 or c == 0, WHITE if r == 0 else INK)
            cell.fill.solid()
            cell.fill.fore_color.rgb = rgb("111827" if r == 0 else ("FFFFFF" if r % 2 else "F9FAFB"))

    s = new()
    title_bar(s, "Ce que chaque rôle ne peut pas faire")
    add_lines(
        s,
        [
            "Client  —  ouvrir un compte avant le KYC, voir le compte d’un autre, déposer lui-même des fonds.",
            "Conseiller  —  approuver un virement retenu, lire le journal d’audit, créer un administrateur.",
            "Analyste risque  —  valider un KYC, déposer sur un compte, modifier un plafond.",
            "Auditeur  —  modifier le journal, approuver un virement, opérer un compte.",
            "Administrateur  —  approuver le KYC, approuver un virement, déposer ou retirer.",
            "",
            "Ces refus sont portés par l’API. Masquer un bouton dans l’interface ne suffit pas.",
        ],
        0.7,
        1.25,
        12,
        5.4,
        18,
    )

    s = new(True)
    add_text(s, "Le flux suit le rôle.", 0.7, 2.3, 12, 0.7, 32, True, WHITE)
    add_text(
        s,
        "Le client agit sur ses comptes. Le conseiller ouvre la relation. L’analyste libère ou refuse un virement sensible. L’auditeur contrôle. L’administrateur paramètre.",
        0.7,
        3.2,
        11.5,
        1.4,
        18,
        False,
        "E5E7EB",
    )

    total = len(slides)
    for i, slide in enumerate(slides, start=1):
        if i not in (1, total):
            footer(slide, i, total)

    prs.save(OUT)
    print(OUT)


if __name__ == "__main__":
    build()
