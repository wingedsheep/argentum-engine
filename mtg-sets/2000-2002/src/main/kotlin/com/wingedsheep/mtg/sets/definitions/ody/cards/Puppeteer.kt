package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Puppeteer — Odyssey #97
 * {2}{U} · Creature — Human Wizard · 1/2
 *
 * {U}, {T}: You may tap or untap target creature.
 *
 * "You may tap or untap target creature" is the [com.wingedsheep.mtg.sets.definitions.mkm.cards.GraniteWitness]
 * idiom on an activated ability: [Effects.May] around a two-[Mode] modal over the single declared
 * target, with `countsAsModalSpell = false`. The target is chosen on activation; tap-or-untap is
 * chosen on resolution.
 */
val Puppeteer = card("Puppeteer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{U}, {T}: You may tap or untap target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(creature), "Tap target"),
                    Mode.noTarget(Effects.Untap(creature), "Untap target")
                ),
                chooseCount = 1,
                countsAsModalSpell = false
            )
        )
        description = "{U}, {T}: You may tap or untap target creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Scott M. Fischer"
        flavorText = "\"Getting people to do what you want is merely a matter of telling them what they want to hear.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/1/819d5bd2-02bf-4a22-a656-764425711c29.jpg?1783945257"
    }
}
