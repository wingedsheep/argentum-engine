package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DreadCacodemon = card("Dread Cacodemon") {
    manaCost = "{7}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 8
    toughness = 8
    oracleText = "When this creature enters, if you cast it from your hand, destroy all creatures your opponents " +
        "control, then tap all other creatures you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt(Zone.HAND)
        effect = Patterns.Group.destroyAll(GroupFilter.AllCreaturesOpponentsControl) then
            Patterns.Group.tapAll(GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Izzy"
        flavorText = "Those who hear its roar perish. The lucky ones only feel its fetid breath."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed5d7539-e27c-46b6-8029-744c3b5fbfd8.jpg?1783941226"
        ruling("2011-09-22", "If you put Dread Cacodemon directly onto the battlefield from your hand, perhaps because of Kaalia of the Vast’s ability, its ability won’t trigger.")
        ruling("2013-09-20", "If a creature (such as Clone) enters the battlefield as a copy of this creature, the copy’s “enters-the-battlefield” ability will still trigger as long as you cast that creature spell from your hand.")
    }
}
