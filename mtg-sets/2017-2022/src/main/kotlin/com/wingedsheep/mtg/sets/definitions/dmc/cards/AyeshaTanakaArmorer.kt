package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val AyeshaTanakaArmorer = card("Ayesha Tanaka, Armorer") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 4
    oracleText = "Whenever Ayesha Tanaka attacks, look at the top four cards of your library. You may put any " +
        "number of artifact cards with mana value less than or equal to Ayesha Tanaka's power from among " +
        "them onto the battlefield tapped. Put the rest on the bottom of your library in a random order.\n" +
        "Ayesha Tanaka can't be blocked as long as defending player controls three or more artifacts."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(4))
            val (chosen, rest) = chooseAnyNumberSplit(
                from = cards,
                filter = GameObjectFilter.Artifact.manaValueAtMostDynamic(DynamicAmounts.sourcePower()),
                showAllCards = true,
                prompt = "Choose artifacts to put onto the battlefield tapped",
                selectedLabel = "Put onto the battlefield tapped",
                remainderLabel = "Put on the bottom"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.CANT_BE_BLOCKED.name, GroupFilter.source())
        condition = Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Artifact).count(), ComparisonOperator.GTE, 3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Aurore Folny"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dab74812-89c9-42e2-8b9d-bf5b35a7cf7e.jpg?1783921467"
        ruling("2022-09-09", "Ayesha's power is checked only once, as the triggered ability resolves. If it is no longer on the battlefield at that point, use its power as it last existed on the battlefield.")
        ruling("2022-09-09", "Each of the artifact cards needs to have mana value less than or equal to Ayesha's Power. It's not the total mana value of all the artifact cards.")
    }
}
