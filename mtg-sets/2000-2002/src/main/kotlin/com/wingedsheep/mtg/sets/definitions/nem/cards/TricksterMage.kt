package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TricksterMage = card("Trickster Mage") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{U}, {T}, Discard a card: You may tap or untap target artifact, creature, or land."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap, Costs.Discard())
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(Mode.noTarget(Effects.Tap(t)), Mode.noTarget(Effects.Untap(t))),
                countsAsModalSpell = false
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Alan Rabinowitz"
        flavorText = "\"If it ain't broke, I'll break it. If it *is* broke, I'll fix it.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b31b2e24-1a70-48bd-8946-ff29e12c6f3d.jpg?1783945830"
    }
}
