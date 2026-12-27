package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BonusRound = card("Bonus Round") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, whenever a player casts an instant or sorcery spell, that player copies it and may choose new targets for the copy."

    spell {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery),
            effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copier = Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Lake Hurwitz"
        flavorText = "When the twin-spell bonus round begins, the crowd rises to its feet in anticipation of incredible combinations."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e21aa266-4264-4e02-9403-02930e641573.jpg?1783934859"
        ruling("2018-06-08", "If the spell that’s copied is modal (that is, it says “Choose one —” or the like), the copy will have the same mode. Its controller can’t choose a different one.")
        ruling("2018-06-08", "The copy that Bonus Round’s ability creates is created on the stack, so it’s not “cast.” Abilities that trigger when a player casts a spell (like Bonus Round’s ability itself) won’t trigger.")
        ruling("2018-06-08", "The controller of the spell that caused Bonus Round’s ability to trigger also controls the copy.")
        ruling("2018-06-08", "The controller of the copy can’t choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2018-06-08", "Bonus Round’s ability will copy any instant or sorcery spell, not just one with targets.")
        ruling("2018-06-08", "If the spell that’s copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2018-06-08", "A copy is created even if the spell that caused Bonus Round’s ability to trigger has been countered by the time that ability resolves. The copy resolves before the original spell.")
        ruling("2018-06-08", "The copy will have the same targets as the spell it’s copying unless its controller chooses new ones. That player may change any number of the targets, including all of them or none of them. The new targets must be legal.")
    }
}
