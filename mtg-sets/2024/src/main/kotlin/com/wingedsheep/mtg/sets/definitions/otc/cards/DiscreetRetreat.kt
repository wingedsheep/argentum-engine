package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DiscreetRetreat = card("Discreet Retreat") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: Add two mana of any one color. Spend this mana only to cast outlaw " +
        "spells or activate abilities of outlaw sources.\" (Assassins, Mercenaries, Pirates, Rogues, and " +
        "Warlocks are outlaws.)\n" +
        "Whenever you cast your first outlaw spell each turn, you draw a card and you lose 1 life."

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Tap,
                effect = Effects.AddAnyColorMana(
                    2,
                    restriction = ManaRestriction.AnyOf(
                        Subtype.OUTLAW_TYPES.map { ManaRestriction.SubtypeSpellsOrAbilitiesOnly(it.value) }
                    )
                ),
                isManaAbility = true,
                timing = TimingRule.ManaAbility
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Any.withAnyOfSubtypes(Subtype.OUTLAW_TYPES))
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b221b4d0-7d9f-45bf-8bcd-ce0cea01abdf.jpg?1783911966"
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn’t matter if it has more than one of those creature types; as long as it has at least one, it’s an outlaw.")
        ruling("2024-04-12", "“Outlaw sources” include any objects with at least one of the Assassin, Mercenary, Pirate, Rogue, or Warlock creature types. This means you could spend the mana to activate the ability of an outlaw creature you control or an outlaw card in your hand or graveyard, for example.")
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it’s referring only to permanents with one or more of the creature types specified above. Notably, it’s not referring to any spell or card not on the battlefield. However, other abilities may refer to an “outlaw spell” or “outlaw card” in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
        ruling("2024-04-12", "You may spend the two mana added by the ability granted by Discreet Retreat on the same spell or activated ability or two different spells and/or activated abilities.")
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can’t choose outlaw.")
    }
}
