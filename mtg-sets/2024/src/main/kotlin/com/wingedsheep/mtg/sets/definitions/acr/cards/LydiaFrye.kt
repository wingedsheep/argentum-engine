package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val LydiaFrye = card("Lydia Frye") {
    manaCost = "{2}{U/B}"
    colorIdentity = "BU"
    typeLine = "Legendary Creature — Human Assassin"
    power = 3
    toughness = 2
    oracleText = "Lydia Frye can't be blocked by creatures with power 3 or greater.\n" +
        "At the beginning of your end step, surveil X, where X is the number of tapped Assassins you control. (Look at the top X cards of your library, then put any number of them into your graveyard and the rest on top of your library in any order.)"

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtLeast(3))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Surveil(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.tapped().withSubtype("Assassin")).count()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Mandy Jurgens"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dd6c700-f961-484a-8fe2-57107f5b7717.jpg?1783910969"
        ruling("2024-07-05", "Once Lydia Frye has been blocked, increasing the blocking creature’s power to 3 or greater won’t cause Lydia Frye to become unblocked.")
        ruling("2024-07-05", "The value of X is calculated only once, as Lydia Frye’s last ability resolves.")
    }
}
