package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtectionFromCardType
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PristineAngel = card("Pristine Angel") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "As long as this creature is untapped, it has protection from artifacts and from each color.\n" +
        "Whenever you cast a spell, you may untap this creature."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantProtectionFromToGroup(ProtectionScope.Colors(Color.entries.toSet()), GroupFilter.source())
        condition = Conditions.SourceIsUntapped
    }

    staticAbility {
        ability = GrantProtectionFromCardType(CardType.ARTIFACT, GroupFilter.source())
        condition = Conditions.SourceIsUntapped
    }

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.May(Effects.Untap(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0cabc4c-0c2b-4004-9676-aba151a9242f.jpg?1783944452"
    }
}
