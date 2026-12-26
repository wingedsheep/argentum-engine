package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Instigator = card("Instigator") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}{B}{B}, {T}, Discard a card: Creatures target player controls attack this turn if able."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}{B}"), Costs.Tap, Costs.DiscardCard)
        val t = target(Targets.Player)
        effect = Effects.MustAttackGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t).didntAttackThisTurn()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Fred Fields"
        flavorText = "The desecration of their dead makes even the Saprazzans careless."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e3f57af-17d4-4a4c-ae46-fe37f97466fa.jpg?1783945950"
        ruling("2004-10-04", "There is no penalty if the creatures are unable to attack.")
    }
}
