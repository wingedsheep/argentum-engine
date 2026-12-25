package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val VihaanGoldwaker = card("Vihaan, Goldwaker") {
    manaCost = "{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Dwarf Warlock"
    power = 3
    toughness = 3
    oracleText = "Other outlaws you control have vigilance and haste. (Assassins, Mercenaries, Pirates, Rogues, and " +
        "Warlocks are outlaws.)\n" +
        "At the beginning of combat on your turn, you may have Treasures you control become 3/3 Construct " +
        "Assassin artifact creatures in addition to their other types until end of turn."

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Creature.youControl().withAnyOfSubtypes(Subtype.OUTLAW_TYPES), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().withAnyOfSubtypes(Subtype.OUTLAW_TYPES), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        optional = true
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.TREASURE).youControl())) {
            Effects.BecomeCreature(
                target = it,
                power = 3,
                toughness = 3,
                creatureTypes = setOf("Construct", "Assassin"),
                addTypes = setOf("ARTIFACT")
            )
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b549690-72eb-4244-bb66-996a2bd1027e.jpg?1783911971"
        ruling("2024-04-12", "Treasures you control will keep any abilities they previously had while they’re creatures.")
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn’t matter if it has more than one of those creature types; as long as it has at least one, it’s an outlaw.")
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it’s referring only to permanents with one or more of the creature types specified above. Notably, it’s not referring to any spell or card not on the battlefield. However, other abilities may refer to an “outlaw spell” or “outlaw card” in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can’t choose outlaw.")
        ruling("2024-04-12", "If a Treasure you control is already a creature when Vihaan’s second ability resolves and you choose to apply its effect to all Treasures you control, that effect will overwrite any previous effects that set that creature’s power and toughness to specific numbers. Effects that otherwise modify its power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
    }
}
