package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NightDay = card("Night // Day") {
    colorIdentity = "WB"

    layout = CardLayout.SPLIT

    face("Night") {
        manaCost = "{B}"
        typeLine = "Instant"
        oracleText = "Target creature gets -1/-1 until end of turn."

        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(-1, -1, t)
        }
    }

    face("Day") {
        manaCost = "{2}{W}"
        typeLine = "Instant"
        oracleText = "Creatures target player controls get +1/+1 until end of turn."

        spell {
            val t = target(Targets.Player)
            effect = Patterns.Group.modifyStatsForAll(
                1, 1, GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t))
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Christopher Moeller & Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8f109f1-9798-4bd3-b51a-49f173251dfd.jpg?1783945327"
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
    }
}
