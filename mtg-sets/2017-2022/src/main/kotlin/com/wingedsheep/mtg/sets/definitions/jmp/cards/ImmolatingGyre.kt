package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ImmolatingGyre = card("Immolating Gyre") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Immolating Gyre deals X damage to each creature and planeswalker you don't control, where X is the number of instant and sorcery cards in your graveyard."

    spell {
        val spells = GameObjectFilter.Instant or GameObjectFilter.Sorcery
        effect = Patterns.Group.dealDamageToAll(
            amount = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, spells),
            filter = GroupFilter(GameObjectFilter.CreatureOrPlaneswalker.youDontControl())
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "20"
        artist = "Campbell White"
        flavorText = "\"Nice army you had there.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd0b8aee-fbfb-470f-9ac2-64fce0b4b2fb.jpg?1783930503"
        ruling("2020-06-23", "Because Immolating Gyre is still on the stack while it’s resolving, it doesn’t count towards the value of X.")
        ruling("2020-06-23", "In a Two-Headed Giant game, Immolating Gyre deals damage to your teammate’s creatures and planeswalkers.")
    }
}
