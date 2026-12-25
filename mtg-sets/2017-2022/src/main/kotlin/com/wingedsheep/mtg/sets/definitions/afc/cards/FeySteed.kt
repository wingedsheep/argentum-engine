package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FeySteed = card("Fey Steed") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elk"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, another target attacking creature you control gains " +
        "indestructible until end of turn.\n" +
        "Whenever a creature or planeswalker you control becomes the target of a spell or ability an " +
        "opponent controls, you may draw a card."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.AttackingCreature.youControl().other())
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.CreatureOrPlaneswalker.youControl()).becomesTarget(byOpponent = true)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Jonathan Kuo"
        flavorText = "Ride into legend."
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce2bfc76-04b4-46ed-b495-33221256afbb.jpg?1783926258"
    }
}
