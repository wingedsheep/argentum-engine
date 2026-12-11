package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sigil Tracer
 * {1}{U}{U}
 * Creature — Merfolk Wizard
 * 2/2
 * {1}{U}, Tap two untapped Wizards you control: Copy target instant or sorcery spell.
 * You may choose new targets for the copy.
 *
 * The tap cost has no {T} symbol, so any two untapped Wizards — Sigil Tracer itself included,
 * summoning sick or not — can pay it.
 */
val SigilTracer = card("Sigil Tracer") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "{1}{U}, Tap two untapped Wizards you control: Copy target instant or sorcery spell. You may choose new targets for the copy."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{U}"),
            Costs.TapPermanents(2, GameObjectFilter.Permanent.withSubtype("Wizard"))
        )
        val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.CopyTargetSpell(spell)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Dan Murayama Scott"
        flavorText = "\"The reflection is true. It is you who are distorted and false.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c9341e6-b899-418d-916f-550775af419f.jpg?1783942796"
        ruling("2008-04-01", "Since the activated ability doesn't have a tap symbol in its cost, you can tap creatures (including Sigil Tracer itself) that haven't been under your control since your most recent turn began to pay the cost.")
        ruling("2008-04-01", "If the spell is modal (that is, it says \"choose one —\" or \"choose two —\"), the choice of mode(s) can't be changed.")
        ruling("2008-04-01", "Sigil Tracer's ability can copy an instant or sorcery spell that isn't targeted.")
        ruling("2008-04-01", "If the controller of the original spell chose to pay an alternative cost (such as prowl) or an additional cost, that choice is also copied.")
    }
}
