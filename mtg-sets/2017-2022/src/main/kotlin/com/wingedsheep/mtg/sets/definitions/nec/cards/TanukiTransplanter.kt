package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ManaExpiry

val TanukiTransplanter = card("Tanuki Transplanter") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Artifact Creature — Equipment Dog"
    power = 2
    toughness = 4
    oracleText = "Whenever this creature or equipped creature attacks, add an amount of {G} equal to its power. " +
        "Until end of turn, you don't lose this mana as steps and phases end.\n" +
        "Reconfigure {3} ({3}: Attach to target creature you control; or unattach from a creature. " +
        "Reconfigure only as a sorcery. While attached, this isn't a creature.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.sourceItself() or GameObjectFilter.Creature.attachedToBySource()).attacks()
        effect = Effects.AddMana(
            Color.GREEN, DynamicAmounts.triggeringPower(),
            expiry = ManaExpiry.KEPT_UNTIL_END_OF_TURN
        )
    }

    reconfigure("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Oleksandr Kozachenko"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45ea5ead-9fd8-4909-96aa-d4e970891c93.jpg?1783923988"
        ruling("2022-02-18", "Although it causes an Equipment to become attached to a creature, reconfigure is not an “equip ability” for the purpose of cards like Fighter Class and Leonin Shikari.")
        ruling("2022-02-18", "If Tanuki Transplanter attacks, use its power to determine how much {G} to add. If equipped creature attacks, use its power. In either case, use the power as the triggered ability resolves. Also in either case, if the creature isn't on the battlefield at that time, use its power as it last existed on the battlefield to determine how much {G} to add.")
        ruling("2022-02-18", "Similarly, if an Equipment is tapped, its reconfigure abilities may still be activated and it may still become attached to creatures. Becoming attached doesn't untap it. In most cases, an attached Equipment being tapped won't affect gameplay, but it will be relevant if it becomes unattached again before it untaps.")
        ruling("2022-02-18", "Attaching an Equipment with reconfigure to a creature causes that Equipment to stop being a creature until it becomes unattached. It also loses any creature subtypes it had.")
        ruling("2022-02-18", "As soon as an Equipment creature with reconfigure stops being a creature, any Equipment and Auras with enchant creature abilities become unattached. Auras that can enchant an Equipment that isn't a creature remain attached to it.")
        ruling("2022-02-18", "An Equipment creature can never become attached to itself. If an effect tries to do this, nothing happens.")
        ruling("2022-02-18", "An Equipment doesn't become tapped when the permanent it's attached to becomes tapped. For example, if you attack with a creature that is equipped with Acquisition Octopus, then use reconfigure to unattach Acquisition Octopus after combat, the Octopus will be untapped and could be used to block during your opponent's turn.")
        ruling("2022-02-18", "If an Equipment with reconfigure somehow loses its abilities while it is attached, the effect causing it to not be a creature continues to apply until it becomes unattached.")
        ruling("2022-02-18", "An Equipment creature with reconfigure can be attached to creatures by effects other than its reconfigure ability, such as the activated ability of Brass Squire.")
        ruling("2022-02-18", "If a permanent with reconfigure is somehow still a creature after it becomes attached (perhaps due to an effect like that of March of the Machines), it immediately becomes unattached from the equipped creature.")
        ruling("2022-02-18", "Reconfigure represents two activated abilities. Reconfigure [cost] means “[Cost]: Attach this permanent to another target creature you control. Activate only as a sorcery,” and “[Cost]: Unattach this permanent. Activate only if this permanent is attached to a creature and only as a sorcery.”")
    }
}
