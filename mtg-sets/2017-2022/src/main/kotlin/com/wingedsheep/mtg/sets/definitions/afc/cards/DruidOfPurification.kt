package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DruidOfPurification = card("Druid of Purification") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, starting with you, each player may choose an artifact or enchantment " +
        "you don't control. Destroy each permanent chosen this way."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachStartingWithYou) {
                val candidates = gather(GameObjectFilter.ArtifactOrEnchantment.withControllerPredicate(
                    ControllerPredicate.Not(ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.PlayerRef(Player.ControllerOfSource)))
                ))
                chooseUpTo(
                    1, from = candidates, useTargetingUI = true,
                    prompt = "Choose an artifact or enchantment to destroy"
                )
            }
            destroy(chosen)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Jake Murray"
        flavorText = "\"Return to the earth and the wind.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/096c2b28-3e29-4c27-998d-51bff0ba96c5.jpg?1783926244"
        ruling("2021-07-23", "Players make their choices in turn order and get to know what choices were made before theirs. They may choose an artifact or an enchantment that was already chosen by another player. Once all players have made their choices, the permanents are destroyed simultaneously.")
    }
}
