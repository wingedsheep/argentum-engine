package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AssaultSuit = card("Assault Suit") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2, has haste, can't attack you or planeswalkers you control, and can't " +
        "be sacrificed.\n" +
        "At the beginning of each opponent's upkeep, you may have that player gain control of equipped " +
        "creature until end of turn. If you do, untap it.\n" +
        "Equip {3}"

    staticAbility { ability = ModifyStats(2, 2, GroupFilter.attachedCreature()) }
    staticAbility { ability = GrantKeyword(Keyword.HASTE) }
    staticAbility { ability = CantAttackYou(GroupFilter.attachedCreature(), coversPlaneswalkers = true) }
    staticAbility { ability = CantBeSacrificed(GroupFilter.attachedCreature()) }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        val creature = EffectTarget.EquippedCreature
        effect = Effects.If(
            condition = Conditions.EntityMatches(creature, GameObjectFilter.Creature),
            then = Effects.May(
                Effects.GiveControl(creature, EffectTarget.PlayerRef(Player.TriggeringPlayer), Duration.EndOfTurn) then
                    Effects.Untap(creature),
                prompt = "Have this opponent gain control of the equipped creature until end of turn and untap it?",
            ),
        )
        description = "At the beginning of each opponent's upkeep, you may have that player gain control of " +
            "equipped creature until end of turn. If you do, untap it."
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/5074e318-ef4e-4779-988c-d2e043c41cfb.jpg?1783938863"
        ruling("2014-11-07", "If an effect instructs you to sacrifice a creature, and you control any creatures other than the creature equipped with Assault Suit, you must sacrifice one of them. You can't try to sacrifice the equipped creature, fail, and therefore ignore the effect.")
        ruling("2014-11-07", "The equipped creature can't be sacrificed for any reason. If an effect instructs you to sacrifice it, you can't and it remains on the battlefield. You also can't sacrifice it to pay a cost that requires you to sacrifice a creature.")
    }
}
