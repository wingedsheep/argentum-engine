package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val GlintRaker = card("Glint Raker") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "This creature gets +X/+0, where X is the greatest mana value among artifacts you control.\n" +
        "Whenever this creature deals combat damage to a player, you may reveal that many cards from the " +
        "top of your library. Put an artifact card revealed this way into your hand and the rest into your " +
        "graveyard."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantDynamicStats(
            GroupFilter.source(), DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).maxManaValue(), DynamicAmounts.fixed(0)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.triggerDamageAmount()), revealed = true)
            val (artifact, rest) = chooseExactlySplit(
                1, cards, filter = GameObjectFilter.Artifact, showAllCards = true,
                prompt = "Choose an artifact to put into your hand",
                selectedLabel = "Put into your hand", remainderLabel = "Put into your graveyard"
            )
            toHand(artifact)
            toGraveyard(rest)
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7520ee10-3ed1-40eb-86a0-3e463a5fba76.jpg?1783919721"
        ruling("2022-10-14", "If an artifact on the battlefield has an {X} in its mana cost, that X is 0.")
    }
}
