package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PactWeapon = card("Pact Weapon") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Artifact — Equipment"
    oracleText = "As long as this Equipment is attached to a creature, you don't lose the game for having 0 or less " +
        "life.\n" +
        "Whenever equipped creature attacks, draw a card and reveal it. The creature gets +X/+X until end " +
        "of turn and you lose X life, where X is that card's mana value.\n" +
        "Equip—Discard a card."

    staticAbility {
        ability = GrantCantLoseGameFromLife
        condition = Conditions.EntityMatches(EffectTarget.EquippedCreature, GameObjectFilter.Creature)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.Pipeline {
            // Only a card actually drawn counts: a replaced draw gives no bonus and no life loss.
            val toDraw = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You))
            run(Effects.DrawCards(1))
            val drawn = filter(toDraw, GameObjectFilter.Any.currentlyIn(Zone.HAND))
            reveal(drawn)
            val value = DynamicAmounts.manaValueSumOf(drawn)
            run(Effects.ModifyStats(value, value, EffectTarget.TriggeringEntity) then Effects.LoseLife(value, EffectTarget.Controller))
        }
    }

    activatedAbility {
        cost = Costs.DiscardCard
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
        timing = TimingRule.SorcerySpeed
        isEquipAbility = true
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "139"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20b0cf66-c6ec-4ff6-96a5-334e2c9c7818.jpg?1783922757"
        ruling("2022-06-10", "Similarly, if an opponent gains control of the equipped creature without gaining control of Pact Weapon and attacks with it, you will draw a card, reveal it, and lose life.")
        ruling("2022-06-10", "If the card draw is replaced with another effect, the equipped creature won't get any bonus to its power and toughness and you won't lose any life. This is true even if the card draw is replaced by one or more card draws.")
        ruling("2022-06-10", "If an opponent gains control of the creature that Pact Weapon is attached to but doesn't also gain control of Pact Weapon, you still control Pact Weapon and still don't lose the game for having 0 or less life as long as it is attached.")
    }
}
