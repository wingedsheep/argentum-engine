package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OnduSpiritdancer = card("Ondu Spiritdancer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Cleric"
    power = 3
    toughness = 3
    oracleText = "Whenever an enchantment you control enters, you may create a token that's a copy of it. Do this " +
        "only once each turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        optional = true
        effectOncePerTurn = true
        effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "723"
        artist = "Tran Nguyen"
        flavorText = "\"We travel to know the land—its sacred spirit, its perils and blessings.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71991921-a860-44fe-9005-bf604c723167.jpg?1783915484"
        ruling("2023-07-28", "Any enters-the-battlefield abilities of the copied enchantment will trigger when the token enters the battlefield. Any \"as [this enchantment] enters the battlefield\" or \"[this enchantment] enters the battlefield with\" abilities of the enchantment will also work.")
        ruling("2023-07-28", "If an Aura is put onto the battlefield without being cast, such as by being created as a token, the Aura's controller-to-be chooses what it will enchant as it enters the battlefield. An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If an Aura token can't legally be attached to anything, it isn't created.")
        ruling("2023-07-28", "If the copied enchantment is a token, the token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2023-07-28", "Once you choose to create a token copy of an enchantment during the resolution of Ondu Spiritdancer's ability, that ability won't trigger again that turn, no matter how many more enchantments enter the battlefield under your control.")
        ruling("2023-07-28", "Each token copies exactly what was printed on the original enchantment and nothing else (unless that enchantment is copying something else or is a token; see below). It doesn't copy whether that enchantment is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2023-07-28", "If the copied enchantment has {X} in its mana cost, X is 0.")
        ruling("2023-07-28", "If multiple instances of the ability are on the stack (perhaps because multiple enchantments entered the battlefield under your control at the same time), you will be able to create a token copy of an enchantment for only one of those instances. Once you do that, other instances will do nothing as they resolve.")
        ruling("2023-07-28", "If the copied enchantment is copying something else, then the token enters the battlefield as whatever that enchantment copied.")
    }
}
