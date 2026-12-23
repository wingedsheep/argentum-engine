package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TelimTorsEdict = card("Telim'Tor's Edict") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Exile target permanent you own or control.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou() or GameObjectFilter.Permanent.youControl()))
        effect = Effects.Exile(permanent) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "198"
        artist = "Kev Walker"
        flavorText = "\"Execution awaits the dissenter.\"\n—Kasib ibn Naji, *Letters*"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/088a60f0-2224-4e00-a06a-1d376c8d82a4.jpg?1783947071"
    }
}
