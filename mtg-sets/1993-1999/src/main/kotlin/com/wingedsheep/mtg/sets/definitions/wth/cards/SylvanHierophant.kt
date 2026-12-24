package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SylvanHierophant = card("Sylvan Hierophant") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "When this creature dies, exile it, then return another target creature card from your graveyard " +
        "to your hand."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou(), zone = Zone.GRAVEYARD, excludeSelf = true))
        effect = Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD) then
            Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Brian Durfee"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/432a6908-0ee3-45c5-9089-b7f8cf1184bb.jpg?1783946718"
        ruling("2008-04-01", "If you control Sylvan Hierophant when it goes to the graveyard, you exile the Hierophant and return a creature card from your graveyard to your hand. It doesn't matter whose graveyard the Hierophant goes to.")
        ruling("2008-04-01", "If Sylvan Hierophant is removed from the graveyard before the ability resolves, you still return the targeted creature card from your graveyard to your hand.")
        ruling("2007-05-01", "It targets a creature card in the graveyard. This target is selected when putting the triggered ability on the stack. The wording specifies it has to be a card other than the Hierophant.")
    }
}
