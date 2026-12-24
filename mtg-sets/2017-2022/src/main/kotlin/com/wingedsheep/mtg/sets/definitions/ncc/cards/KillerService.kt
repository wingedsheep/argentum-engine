package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player

val KillerService = card("Killer Service") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create a number of Food tokens equal to the number of opponents you " +
        "have. (They're artifacts with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")\n" +
        "At the beginning of your end step, you may pay {2} and sacrifice a token. If you do, create a 4/4 " +
        "green Rhino Warrior creature token."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateFood(DynamicAmounts.playerCount(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.IfYouDo(Effects.SacrificeOwn(GameObjectFilter.Permanent.token()), Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Rhino", "Warrior"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/2/3/230419f9-a9f7-441d-bad7-0ed867326aa1.jpg?1783922959"
        ),
            successCriterion = SuccessCriterion.PermanentsSacrificed
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/320e941a-5b5b-467c-af35-c1e6b43c9cc6.jpg?1783923354"
        ruling("2022-04-29", "As Killer Service's second ability resolves, you may sacrifice any token, not just a Food token.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
