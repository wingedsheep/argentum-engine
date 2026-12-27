package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ApothecaryWhite = card("Apothecary White") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Cleric"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "Whenever you attack, you create a Food token for each player being attacked. (It's an artifact with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")\n" +
        "{W}, {T}, Tap X untapped Foods you control: Create X 1/1 white Human creature tokens."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.CreateFood(
            DynamicAmounts.countPlayersWith(Player.Each, Conditions.TriggeringAttackersAttackedPlayer(Player.Candidate))
        )
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{W}"), Costs.Tap, Costs.TapXPermanents(GameObjectFilter.Permanent.withSubtype("Food"))
        )
        effect = Effects.CreateToken(
            count = DynamicAmounts.xValue(), power = 1, toughness = 1,
            colors = setOf(Color.WHITE), creatureTypes = setOf("Human")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fedf84e-55ca-4334-a2c1-6e991112bb68.jpg?1783912585"
        ruling("2024-02-02", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can tap Krovod Haunch to pay for Apothecary White's activated ability.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
    }
}
