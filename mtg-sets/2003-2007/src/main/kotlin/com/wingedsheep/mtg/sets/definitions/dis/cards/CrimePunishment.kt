package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrimePunishment = card("Crime // Punishment") {
    colorIdentity = "BGW"
    layout = CardLayout.SPLIT

    face("Crime") {
        manaCost = "{3}{W}{B}"
        typeLine = "Sorcery"
        oracleText = "Put target creature or enchantment card from an opponent's graveyard onto the battlefield under your control."

        spell {
            val t = target(TargetFilter(
                GameObjectFilter.CreatureOrEnchantment.ownedByOpponent(), zone = Zone.GRAVEYARD
            ))
            effect = Effects.PutOntoBattlefieldFromGraveyard(t, underYourControl = true)
        }
    }

    face("Punishment") {
        manaCost = "{X}{B}{G}"
        typeLine = "Sorcery"
        oracleText = "Destroy each artifact, creature, and enchantment with mana value X."

        spell {
            effect = Patterns.Group.destroyAllPipeline(GameObjectFilter.ArtifactCreatureOrEnchantment.manaValueEqualsX())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2edeab08-86eb-4fa8-ba24-23dacb32e0fd.jpg?1783943387"
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
    }
}
