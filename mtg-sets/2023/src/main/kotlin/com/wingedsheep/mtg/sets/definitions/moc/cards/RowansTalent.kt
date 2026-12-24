package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedLoyaltyAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RowansTalent = card("Rowan's Talent") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant planeswalker\n" +
        "Enchanted planeswalker has \"[+1]: Up to one target creature gets +2/+0 and gains first strike and " +
        "trample until end of turn.\"\n" +
        "Whenever you activate a loyalty ability of enchanted planeswalker, copy that ability. You may " +
        "choose new targets for the copy."

    auraTarget = TargetObject(filter = TargetFilter.Planeswalker)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedLoyaltyAbility(1) {
                val t = target(TargetFilter.Creature, optional = true)
                effect = Effects.ModifyStats(2, 0, t) then
                Effects.GrantKeyword(Keyword.FIRST_STRIKE, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    triggeredAbility {
        trigger = Triggers.you.activatesAbility(of = GameObjectFilter.Planeswalker.attachedToBySource(), loyalty = true)
        effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Pauline Voss"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43e4ca86-0ba5-457c-bd18-9c4cc63e47d3.jpg?1783917246"
        ruling("2023-04-14", "Copying a loyalty ability doesn't cause any loyalty counters to be added to or removed from the enchanted planeswalker.")
        ruling("2023-04-14", "You can activate one loyalty ability of each planeswalker you control during each of your turns, whether that ability is one it always has or the one it gains because of Rowan's Talent.")
    }
}
