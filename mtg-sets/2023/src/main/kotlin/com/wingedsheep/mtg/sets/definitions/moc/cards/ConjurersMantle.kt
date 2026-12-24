package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConjurersMantle = card("Conjurer's Mantle") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 and has vigilance.\n" +
        "Whenever equipped creature attacks, look at the top six cards of your library. You may reveal a " +
        "card that shares a creature type with that creature from among them and put it into your hand. " +
        "Put the rest on the bottom of your library in a random order.\n" +
        "Equip {1}"

    staticAbility {
        ability = ModifyStats(1, 1, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            6, GameObjectFilter.Any.sharingCreatureTypeWith(EffectTarget.TriggeringEntity),
            "Reveal a card that shares a creature type with the attacker"
        )
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Fiona Hsieh"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51ddebe2-aad6-4097-ac02-fa6c99f30de7.jpg?1783917292"
        ruling("2023-04-14", "If the equipped creature is no longer on the battlefield as the triggered ability resolves, use its creature types from when it was last on the battlefield.")
        ruling("2023-04-14", "A creature \"shares a creature type\" with the equipped creature if they have at least one creature type in common.")
    }
}
