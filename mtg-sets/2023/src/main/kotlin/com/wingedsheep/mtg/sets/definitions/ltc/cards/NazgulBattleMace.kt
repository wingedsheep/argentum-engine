package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NazgulBattleMace = card("Nazgûl Battle-Mace") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has menace, deathtouch, annihilator 1, and \"Whenever an opponent sacrifices a " +
        "nontoken permanent, put that card onto the battlefield under your control unless that player pays " +
        "3 life.\" (Whenever a creature with annihilator 1 attacks, defending player sacrifices a permanent " +
        "of their choice.)\n" +
        "Equip {3}"

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.Sacrifice(GameObjectFilter.Permanent, 1, EffectTarget.PlayerRef(Player.DefendingPlayer))
            ),
            filter = Filters.EquippedCreature
        )
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.anOpponent.sacrifices(GameObjectFilter.Permanent.nontoken()),
                effect = Effects.MayPay(
                    Effects.PayDynamicLife(DynamicAmounts.fixed(3), Player.TriggeringPlayer), Effects.Nothing,
                    otherwise = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true),
                    decisionMaker = EffectTarget.PlayerRef(Player.TriggeringPlayer)
                )
            ),
            filter = Filters.EquippedCreature
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "510"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a08f237-fc13-475f-860f-011dfa4a1a67.jpg?1783914192"
        ruling("2023-11-03", "If the card leaves the graveyard before the last ability granted by Nazgûl Battle-Mace resolves, the opponent will still have the option to pay 3 life. Regardless of their choice, you can't put the card onto the battlefield, even if it returns to the graveyard before the ability resolves.")
        ruling("2023-11-03", "If you put an Aura on the battlefield using the last ability granted by Nazgûl Battle-Mace, you choose what the Aura will enchant just before it enters the battlefield. An Aura put onto the battlefield this way doesn't target the player or permanent it will enchant, so permanents or players with hexproof may be chosen; however, the chosen recipient must be able to legally be enchanted by the Aura, so a player or permanent with protection from one of the Aura's qualities can't be chosen this way. If there's nothing legal for the Aura to enchant, it stays in the graveyard.")
        ruling("2023-11-03", "If an opponent sacrifices a nontoken permanent as part of paying the cost of a spell or ability, the last ability granted by Nazgûl Battle-Mace will trigger and go on the stack on top of that spell or ability. The ability granted by Nazgûl Battle-Mace will resolve before that spell or ability.")
        ruling("2023-11-03", "If an opponent sacrifices a nontoken permanent, it doesn't matter which graveyard it goes to. The last ability granted by Nazgûl Battle-Mace will trigger.")
        ruling("2023-11-03", "Annihilator abilities trigger and resolve during the declare attackers step. The defending player chooses and sacrifices the required number of permanents before they declare blockers. Any creatures sacrificed this way won't be able to block.")
        ruling("2023-11-03", "If a creature with annihilator is attacking a planeswalker, and the defending player chooses to sacrifice that planeswalker, the attacking creature continues to attack. It may be blocked. If it isn't blocked, it simply won't deal combat damage to anything.")
        ruling("2023-11-03", "If a replacement effect, such as that of Rest in Peace, causes a sacrificed nontoken permanent to be put into a different public zone than a graveyard, the last ability granted by Nazgûl Battle-Mace will still trigger and you will still put the card onto the battlefield under your control if its original controller doesn't pay 3 life.")
        ruling("2023-11-03", "The last ability granted by Nazgûl Battle-Mace triggers whenever an opponent sacrifices a nontoken permanent for any reason, not just due to the annihilator ability.")
    }
}
