package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gideon Jura — Rise of the Eldrazi #21
 * {3}{W}{W} · Legendary Planeswalker — Gideon (loyalty 6)
 *
 *   +2: During target opponent's next turn, creatures that player controls attack Gideon Jura if able.
 *   −2: Destroy target tapped creature.
 *   0: Until end of turn, Gideon Jura becomes a 6/6 Human Soldier creature that's still a
 *      planeswalker. Prevent all damage that would be dealt to him this turn.
 *
 * Modeling notes:
 *  - +2 is a group requirement naming Gideon himself as the defender
 *    ([MustAttackDefender.Source]), dormant until the targeted opponent's next turn
 *    ([Duration.DuringAffectedPlayersNextTurn]) and binding every combat of that turn. The group is
 *    re-read at each declaration, so creatures that player gains later are bound too (ruling).
 */
val GideonJura = card("Gideon Jura") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Planeswalker — Gideon"
    startingLoyalty = 6
    oracleText = "+2: During target opponent's next turn, creatures that player controls attack Gideon Jura if able.\n" +
        "−2: Destroy target tapped creature.\n" +
        "0: Until end of turn, Gideon Jura becomes a 6/6 Human Soldier creature that's still a planeswalker. " +
        "Prevent all damage that would be dealt to him this turn."

    loyaltyAbility(+2) {
        target(Targets.Opponent)
        effect = Effects.MustAttackGroup(
            GroupFilter(Filters.Creature.targetOpponentControls()),
            MustAttackDefender.Source,
            Duration.DuringAffectedPlayersNextTurn
        )
        description = "During target opponent's next turn, creatures that player controls attack Gideon Jura if able."
    }

    loyaltyAbility(-2) {
        val creature = target(TargetFilter.TappedCreature)
        effect = Effects.Destroy(creature)
        description = "Destroy target tapped creature."
    }

    loyaltyAbility(0) {
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = 6,
            toughness = 6,
            creatureTypes = setOf("Human", "Soldier"),
            duration = Duration.EndOfTurn
        ) then Effects.PreventDamage(target = EffectTarget.Self)
        description = "Until end of turn, Gideon Jura becomes a 6/6 Human Soldier creature that's still a " +
            "planeswalker. Prevent all damage that would be dealt to him this turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "21"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0440668-1b0e-437c-9e42-7166dd14dfe5.jpg?1783942009"

        ruling("2011-01-22", "The first ability only affects the declaration of attackers. If a creature is put onto the battlefield attacking (thanks to Hero of Bladehold, Preeminent Captain, or the Ninjutsu ability, for example), that creature's controller may choose the defending player or planeswalker that it will be attacking in the normal way.")
        ruling("2010-06-15", "Gideon Jura's first ability causes creatures to attack him if able. If, during the affected player's declare attackers step, a creature they control is tapped, is affected by a spell or ability that says it can't attack, or is affected by \"summoning sickness,\" then that creature doesn't attack. If there's a cost associated with having a creature attack, the player isn't forced to pay that cost, so the creature doesn't have to attack in that case either.")
        ruling("2010-06-15", "If a creature controlled by the affected player can't attack Gideon Jura (because he's no longer on the battlefield, for example), that player may have it attack you, another one of your planeswalkers, or nothing at all.")
        ruling("2010-06-15", "Gideon Jura's first ability applies during each combat phase of the affected player's next turn (as opposed to applying during the affected player's next combat phase). The distinction is relevant if there are no combat phases during that turn (due to Fatespinner's effect, for example) or there are multiples (due to World at War, for example).")
        ruling("2010-06-15", "Gideon Jura's first ability doesn't lock in what it applies to. That's because the effect states a true thing about a set of creatures, but doesn't actually change the characteristics of those creatures. As a result, whatever creatures the targeted opponent controls during the declare attackers step of their next turn must attack Gideon Jura if able. This includes creatures that come under that player's control after the ability has resolved and creatures that have lost all abilities.")
        ruling("2010-06-15", "Gideon Jura's third ability causes him to become a creature with the creature types Human Soldier. He remains a planeswalker with the planeswalker type Gideon. (He also retains any other card types or subtypes he may have had.) Each subtype is correlated to the proper card type: Gideon is just a planeswalker type (not a creature type), and Human and Soldier are just creature types (not planeswalker types).")
        ruling("2010-06-15", "If Gideon Jura becomes a creature due to his third ability, that doesn't count as having a creature enter. Gideon Jura was already on the battlefield; he only changed his types. Abilities that trigger whenever a creature enters won't trigger.")
        ruling("2010-06-15", "If you activate Gideon Jura's third ability and then unpreventable damage is dealt to him (due to Unstable Footing, for example), that damage has all applicable results: specifically, the damage is marked on Gideon Jura (since he's a creature) and that damage causes that many loyalty counters to be removed from him (since he's a planeswalker). If the total amount of damage marked on Gideon Jura is lethal damage, he's destroyed as a state-based action. If Gideon Jura has no loyalty counters on him, he's put into his owner's graveyard as a state-based action.")
        ruling("2010-06-15", "Say you activate Gideon Jura's third ability, then an opponent gains control of him before combat. You may have any of your creatures attack Gideon Jura (since he's still a planeswalker). Then Gideon Jura may block (since he's a creature). He may block any eligible attacking creature, including one that's attacking him! During combat, he behaves as an attacked planeswalker and/or a blocking creature, as appropriate. For example, he deals combat damage to any creatures he's blocking, but he doesn't deal combat damage to any unblocked creatures that are attacking him.")
        ruling("2010-06-15", "If Gideon Jura becomes a creature, he may be affected by \"summoning sickness.\" You can't attack with him or use any of his {T} abilities (if he gains any) unless he began your most recent turn on the battlefield under your control. Note that summoning sickness cares about when Gideon Jura came under your control, not when he became a creature.")
    }
}
