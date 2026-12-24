package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceLifeGainWith
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlagueDrone = card("Plague Drone") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Rot Fly — If an opponent would gain life, that player loses that much life instead."

    keywords(Keyword.FLYING)

    replacementEffect(
        ReplaceLifeGainWith(
            replacementEffect = Effects.LoseLife(DynamicAmounts.replacementLifeGainAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer)),
            appliesTo = EventPattern.LifeGainEvent(Player.EachOpponent)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47★"
        artist = "Games Workshop"
        flavorText = "High-ranking plaguebearers of Nurgle's realm ride into realspace mounted upon Rot Flies—colossal daemonic insects whose appearance is so repugnant it scars the mind."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50f27998-1f28-4392-bef5-c7e8555158e1.jpg?1783920916"
        ruling("2022-10-07", "Having more than one Plague Drone on the battlefield doesn't have any noticeable effect on life gain. Once the effect of one Plague Drone applies, there is no life gain for the others to apply to.")
        ruling("2022-10-07", "If more than one replacement effect tries to apply to a life gain event, the player who would gain life chooses the order in which they apply. For example, if a player who controls Alhammarret's Archive would gain 3 life while Plague Drone is on the battlefield, that player may choose to have the 3 life become doubled to 6 life and then lose 6 life. The player may also choose to apply Plague Drone first, turning \"gain 3 life\" into \"lose 3 life.\" Alhammarret's Archive would then not apply.")
    }
}
