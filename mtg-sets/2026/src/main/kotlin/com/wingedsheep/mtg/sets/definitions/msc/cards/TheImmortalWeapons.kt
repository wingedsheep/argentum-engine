package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheImmortalWeapons = card("The Immortal Weapons") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 4
    toughness = 4
    oracleText = "When The Immortal Weapons enter, return target instant or sorcery card from your graveyard to " +
        "your hand.\n" +
        "Whenever you cast a noncreature spell, target creature gets +2/+0 and gains menace until end of " +
        "turn. (It can't be blocked except by two or more creatures.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard)
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 0, t) then Effects.GrantKeyword(Keyword.MENACE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "547"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40295a9b-3a5a-402e-8baf-546cdad223b0.jpg?1783903099"
    }
}
