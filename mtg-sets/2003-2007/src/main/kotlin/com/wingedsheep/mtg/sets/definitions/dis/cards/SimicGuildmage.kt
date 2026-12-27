package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SimicGuildmage = card("Simic Guildmage") {
    manaCost = "{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Elf Wizard"
    power = 2
    toughness = 2
    oracleText = "({G/U} can be paid with either {G} or {U}.)\n" +
        "{1}{G}: Move a +1/+1 counter from target creature onto another target creature with the same controller.\n" +
        "{1}{U}: Attach target Aura attached to a permanent to another permanent with the same controller."

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        val (source, destination) = targets(TargetFilter.Creature, count = 2, sameController = true)
        // `sameController` is only checked as targets are chosen; the ruling also asks on resolution.
        // TargetController is the controller of the first target, the source.
        effect = Effects.If(
            condition = Conditions.EntityMatches(
                destination,
                GameObjectFilter.Creature.targetPlayerControls(EffectTarget.TargetController)
            ),
            then = Effects.MoveCounters(
                counterType = CounterType.PLUS_ONE_PLUS_ONE,
                amount = DynamicAmounts.fixed(1),
                source = source,
                destination = destination
            )
        )
        description = "{1}{G}: Move a +1/+1 counter from target creature onto another target creature with the same controller."
    }

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        val aura = target(
            TargetFilter(
                GameObjectFilter.Enchantment.withSubtype("Aura").attachedTo(GameObjectFilter.Permanent)
            )
        )
        // "The same controller" is the current host's controller, not the Aura's.
        effect = Effects.Pipeline(
            descriptionOverride = "Attach target Aura attached to a permanent to another permanent with the same controller"
        ) {
            val host = gather(
                GameObjectFilter.Permanent.hasAttached(
                    GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(aura))
                )
            )
            val hostController = storePlayer(Player.ControllerOf("that permanent", host.asTarget))
            run(
                Effects.AttachToChosenHost(
                    aura,
                    GameObjectFilter.Permanent.targetPlayerControls(hostController.asTarget)
                )
            )
        }
        description = "{1}{U}: Attach target Aura attached to a permanent to another permanent with the same controller."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d77d4ffb-a829-49ca-9c37-c60ba467852c.jpg?1783943388"
        ruling("2006-05-01", "For the first ability, the first target creature doesn’t need to have a +1/+1 counter on it. If it doesn’t, the ability does nothing.")
        ruling("2006-05-01", "For the first ability, if the two target creatures aren’t controlled by the same player when the ability resolves, the ability does nothing. The player who controls the two creatures doesn’t have to be the same player who controlled them when the ability was activated, and that player doesn’t have to be Simic Guildmage’s controller.")
        ruling("2006-05-01", "For the second ability, only the Aura is targeted. When the ability resolves, you choose a permanent to move the Aura onto. It can’t be the permanent the Aura is already attached to, it must be controlled by the player who controls the permanent the Aura is attached to, and it must be able to be enchanted by the Aura. (It doesn’t matter who controls the Aura or who controls Simic Guildmage.) If no such permanent exists, the Aura doesn’t move.")
    }
}
