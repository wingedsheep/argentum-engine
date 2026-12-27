package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OgreMarauder = card("Ogre Marauder") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ogre Warrior"
    power = 3
    toughness = 1
    oracleText = "Whenever this creature attacks, it gains \"this creature can't be blocked\" until end of turn unless defending player sacrifices a creature of their choice."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Sacrifice(GameObjectFilter.Creature),
            suffer = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self),
            player = EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Adam Rex"
        flavorText = "Once freed, the oni demanded more and more sacrifices to appease them. The ogres happily obliged."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f083bd50-d171-4e49-b8e6-972802879c24.jpg?1783944197"
        ruling("2005-02-01", "Ogre Marauder’s ability requires the defending player to sacrifice a creature as the ability resolves, or Ogre Marauder can’t be blocked for the rest of the turn.")
        ruling("2005-02-01", "Attacking with Ogre Marauder a second time would cause a second trigger. If no creature was previously sacrificed, the Marauder already can’t be blocked. Sacrificing a creature for the second trigger will not nullify the first.")
    }
}
