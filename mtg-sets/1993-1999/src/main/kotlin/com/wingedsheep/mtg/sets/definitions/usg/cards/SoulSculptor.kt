package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoulSculptor = card("Soul Sculptor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human"
    power = 1
    toughness = 1
    oracleText = "{1}{W}, {T}: Target creature becomes an enchantment and loses all abilities until a player casts " +
        "a creature spell."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        val untilCast = Duration.UntilCreatureSpellCast
        effect = Effects.GrantStaticAbility(RemoveCardType("CREATURE"), t, untilCast, gainsAbility = false) then
            Effects.GrantStaticAbility(RemoveCardType("ARTIFACT"), t, untilCast, gainsAbility = false) then
            Effects.GrantStaticAbility(RemoveCardType("LAND"), t, untilCast, gainsAbility = false) then
            Effects.GrantStaticAbility(RemoveCardType("PLANESWALKER"), t, untilCast, gainsAbility = false) then
            Effects.GrantStaticAbility(RemoveCardType("BATTLE"), t, untilCast, gainsAbility = false) then
            Effects.LoseAllCreatureTypes(t, untilCast) then
            Effects.AddCardType("ENCHANTMENT", t, untilCast) then
            Effects.RemoveAllAbilities(t, untilCast)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Ciruelo"
        flavorText = "Does the stone mimic life, or did it once live?"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe6ef073-1c83-47a4-b19d-86fb8bed5db9.jpg?1783946365"
        ruling("2008-04-01", "A “creature spell” is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
        ruling("2004-10-04", "The creature stops being a creature (or any other permanent type) and is just an enchantment with no abilities.")
    }
}
