package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GorionWiseMentor = card("Gorion, Wise Mentor") {
    manaCost = "{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "Whenever you cast an Adventure spell, you may copy it. You may choose new targets for the copy."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastAsAdventure))
        effect = Effects.May(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "276"
        artist = "Jason Kang"
        flavorText = "\"You are safest in Candlekeep, Abdel, but I cannot keep you from the world forever.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/001c648a-db66-47f3-8fee-3658b9e76ac2.jpg?1783922694"
        ruling("2022-06-10", "An Adventure spell means an instant or sorcery with the Adventure spell type. Permanent spells that you cast which have an Adventure you aren't casting will not cause this ability to trigger.")
    }
}
