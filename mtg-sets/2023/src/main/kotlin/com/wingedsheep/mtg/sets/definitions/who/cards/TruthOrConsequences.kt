package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity

val TruthOrConsequences = card("Truth or Consequences") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Secret council — Each player secretly votes for truth or consequences, then those votes are " +
        "revealed. You draw cards equal to the number of truth votes. Then choose an opponent at random. " +
        "Truth or Consequences deals 3 damage to that player for each consequences vote."

    spell {
        effect = Effects.Pipeline {
            val (truth, consequences) = secretVote("Truth", "Consequences")
            run(Effects.DrawCards(truth.count))
            val opponent = selectTarget(Targets.Opponent, nonTargeting = true, atRandom = true)
            run(Effects.DealDamage(consequences.count * 3, opponent.asTarget))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "163"
        artist = "Pierre Loyvet"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce8771cc-1042-47b1-b4fa-459c3eeece04.jpg?1783914622"
    }
}
