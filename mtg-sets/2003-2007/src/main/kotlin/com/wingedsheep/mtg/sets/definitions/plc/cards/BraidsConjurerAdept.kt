package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Braids, Conjurer Adept
 * {2}{U}{U}
 * Legendary Creature — Human Wizard
 * 2/2
 * At the beginning of each player's upkeep, that player may put an artifact, creature, or land card
 * from their hand onto the battlefield.
 *
 * Inside [Effects.ForEachPlayer] the upkeep player is the acting player, so they choose from their
 * own hand and the card enters under their control, whoever controls Braids.
 */
val BraidsConjurerAdept = card("Braids, Conjurer Adept") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "At the beginning of each player's upkeep, that player may put an artifact, creature, " +
        "or land card from their hand onto the battlefield."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Patterns.Hand.putFromHand(
                filter = GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land,
                prompt = "You may put an artifact, creature, or land card from your hand onto the battlefield"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "The rifted multiverse became a sea of conflicting realities, each peopled by possible versions of every living being."
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f16252d-0692-43f6-b980-ed9a6d937637.jpg?1783943163"
        ruling("2020-08-07", "Braids's effect doesn't count as playing a land if you put one onto the battlefield with it. You can still play a land for the turn during your main phase.")
        ruling("2020-08-07", "If the permanent you put onto the battlefield has an ability that triggers at the beginning of your upkeep, it won't trigger during that upkeep.")
    }
}
