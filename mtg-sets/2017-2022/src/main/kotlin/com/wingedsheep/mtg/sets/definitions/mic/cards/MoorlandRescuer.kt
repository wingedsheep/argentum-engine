package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoorlandRescuer = card("Moorland Rescuer") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 4
    toughness = 4
    oracleText = "When this creature dies, return any number of other creature cards with total power X or less " +
        "from your graveyard to the battlefield, where X is this creature's power. Exile this card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature.otherThan(EffectTarget.Self))
            val chosen = chooseAnyNumber(
                creatures,
                restrictions = listOf(SelectionRestriction.TotalPowerAtMost(maxAmount = DynamicAmounts.triggeringPower())),
                prompt = "Return any number of other creatures with total power at most Moorland Rescuer's last power"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Justyna Dura"
        flavorText = "\"Hold on tight, little one. I'll get you to safety.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c293b8c-3ebc-4d14-b0a6-5e41d966cba1.jpg?1783925382"
        ruling("2021-09-24", "Moorland Rescuer's ability uses the power Moorland Rescuer had when it was last on the battlefield, not its power in the graveyard.")
        ruling("2021-09-24", "If Moorland Rescuer is exiled from its owner's graveyard in response to its triggered ability, the creature cards will still be returned to the battlefield.")
    }
}
