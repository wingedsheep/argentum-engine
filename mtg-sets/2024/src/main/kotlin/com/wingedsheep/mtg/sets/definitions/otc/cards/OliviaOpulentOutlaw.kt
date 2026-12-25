package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OliviaOpulentOutlaw = card("Olivia, Opulent Outlaw") {
    manaCost = "{1}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Vampire Assassin"
    power = 3
    toughness = 3
    oracleText = "Flying, lifelink\n" +
        "Whenever one or more outlaws you control deal combat damage to a player, create a Treasure token. " +
        "(Assassins, Mercenaries, Pirates, Rogues, and Warlocks are outlaws.)\n" +
        "{3}, Sacrifice two Treasures: Put two +1/+1 counters on each creature you control. Activate only " +
        "as a sorcery."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withAnyOfSubtypes(Subtype.OUTLAW_TYPES)).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.CreateTreasure()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.SacrificeMultiple(2, GameObjectFilter.Permanent.withSubtype(Subtype.TREASURE)))
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, it) }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55e6c31b-f9e9-4e42-a875-985d99300d9d.jpg?1783911972"
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can’t choose outlaw.")
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn’t matter if it has more than one of those creature types; as long as it has at least one, it’s an outlaw.")
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it’s referring only to permanents with one or more of the creature types specified above. Notably, it’s not referring to any spell or card not on the battlefield. However, other abilities may refer to an “outlaw spell” or “outlaw card” in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
    }
}
