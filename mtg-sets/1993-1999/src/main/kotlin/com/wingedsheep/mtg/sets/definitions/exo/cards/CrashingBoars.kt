package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CrashingBoars = card("Crashing Boars") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Boar"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, defending player chooses an untapped creature they control. That " +
        "creature blocks this creature this turn if able."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachPlayer(Player.DefendingPlayer, Effects.Pipeline {
            val candidates = gather(GameObjectFilter.Creature.untapped(), player = Player.You)
            val blocker = chooseExactly(1, candidates, prompt = "Choose a creature to block Crashing Boars")
            run(Effects.ForceBlock(blocker.asTarget))
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Ron Spencer"
        flavorText = "Bores ruin a party. Boars are party to ruin."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2965bd5-4f16-443a-9133-adb92cf0e12b.jpg?1783946507"
        ruling("2004-10-04", "If the chosen creature is not still untapped at the time blockers are declared, it does not have to block.")
        ruling("2004-10-04", "The ability is not optional. If there are no untapped creatures to choose, then the ability does nothing.")
    }
}
