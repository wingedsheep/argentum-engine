package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RazorfieldRipper = card("Razorfield Ripper") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Equipment Rhino"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature or equipped creature attacks, you get {E} (an energy counter), then it " +
        "gets +X/+X until end of turn, where X is the amount of {E} you have.\n" +
        "Reconfigure—Pay {2} or {E}{E}{E}. (Pay {2} or {E}{E}{E}: Attach to target creature you control; " +
        "or unattach from a creature. Reconfigure only as a sorcery. While attached, this isn't a creature.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.GetEnergy(1) then Effects.ModifyStats(DynamicAmounts.energyCount(), DynamicAmounts.energyCount(), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.GetEnergy(1) then Effects.ModifyStats(DynamicAmounts.energyCount(), DynamicAmounts.energyCount(), EffectTarget.TriggeringEntity)
    }

    reconfigure("{2}")

    activatedAbility {
        cost = Costs.PayPlayerCounters(CounterType.ENERGY, 3)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.AttachEquipment(t)
        timing = TimingRule.SorcerySpeed
    }

    activatedAbility {
        cost = Costs.PayPlayerCounters(CounterType.ENERGY, 3)
        effect = Effects.UnattachEquipment()
        timing = TimingRule.SorcerySpeed
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Any.attachedTo(GameObjectFilter.Creature))))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Samuel Perin"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2dc5aa4f-90c0-4a14-8a26-33780c7366c8.jpg?1783911427"
        ruling("2024-06-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing theme down on paper or using dice, but any method that is clear and mutually agreeable is fine. (At higher levels of tournament play, dice may not be allowed for tracking counters that players have.)")
        ruling("2024-06-07", "Attaching an Equipment with reconfigure to a creature causes that Equipment to stop being a creature until it becomes unattached. It also loses any creature subtypes it had.")
        ruling("2024-06-07", "Some triggered abilities state that you \"may pay\" a certain amount of {E}. You can't pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2024-06-07", "An Equipment doesn't become tapped when the permanent it's attached to becomes tapped. For example, if you attack with a creature that is equipped with Razorfield Ripper, then use reconfigure to unattach Razorfield Ripper after combat, Razorfield Ripper will be untapped and could be used to block during your opponent's turn.")
        ruling("2024-06-07", "Energy counters are a kind of counter that a player may have. They're not associated with any specific permanents.")
        ruling("2024-06-07", "An Equipment creature with reconfigure can be attached to creatures by effects other than its reconfigure ability, such as the activated ability of Brass Squire.")
        ruling("2024-06-07", "Reconfigure represents two activated abilities. Reconfigure [cost] means \"[Cost]: Attach this permanent to another target creature you control. Activate only as a sorcery,\" and \"[Cost]: Unattach this permanent. Activate only if this permanent is attached to a creature and only as a sorcery.\"")
        ruling("2024-06-07", "The value of X is calculated only once, as Razorfield Ripper's triggered ability resolves.")
        ruling("2024-06-07", "Some spells and abilities that give you {E} may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't get any {E}.")
        ruling("2024-06-07", "Energy counters aren't mana. They don't go away as steps, phases, and turns end, and effects that add mana \"of any type\" can't give you energy counters.")
        ruling("2024-06-07", "If an Equipment with reconfigure somehow loses its abilities while it is attached, the effect causing it to not be a creature continues to apply until it becomes unattached.")
        ruling("2024-06-07", "Similarly, if an Equipment is tapped, its reconfigure abilities may still be activated and it may still become attached to creatures. Becoming attached doesn't untap it. In most cases, an attached Equipment being tapped won't affect gameplay, but it will be relevant if it becomes unattached again before it untaps.")
        ruling("2024-06-07", "As soon as an Equipment creature with reconfigure stops being a creature, any Equipment and Auras with enchant creature abilities become unattached. Auras that can enchant an Equipment that isn't a creature remain attached to it.")
        ruling("2024-06-07", "Some triggered abilities that state that you \"may pay\" a certain amount of {E} describe an effect that happens \"If you do.\" In that case, no player may take actions to try to stop the ability's effect after you make your choice. If the payment is followed by the phrase \"When you do,\" then you'll choose any targets for that reflexive triggered ability and put it on the stack before players can take actions.")
        ruling("2024-06-07", "If a permanent with reconfigure is somehow still a creature after it becomes attached (perhaps due to an effect like that of March of the Machines), it immediately becomes unattached from the equipped creature.")
        ruling("2024-06-07", "Although it causes an Equipment to become attached to a creature, reconfigure is not an \"equip ability\" for the purpose of cards like Fighter Class and Leonin Shikari.")
        ruling("2024-06-07", "{E} is the energy symbol. It represents one energy counter.")
        ruling("2024-06-07", "An Equipment creature can never become attached to itself. If an effect tries to do this, nothing happens.")
        ruling("2024-06-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can't pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2024-06-07", "If a spell or ability with one or more targets states that you \"may pay\" some amount of {E}, and each permanent that it targets has become an illegal target, the spell or ability won't resolve. You can't pay any {E} even if you want to.")
    }
}
