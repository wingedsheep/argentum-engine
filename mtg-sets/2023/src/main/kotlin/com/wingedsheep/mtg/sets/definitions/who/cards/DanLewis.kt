package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DanLewis = card("Dan Lewis") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Noncreature, non-Equipment artifacts you control are Equipment in addition to their other types " +
        "and have \"Equipped creature gets +1/+0\" and equip {1}.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    val artifacts = GroupFilter(GameObjectFilter.Artifact.youControl().notCreature().notSubtype(Subtype.EQUIPMENT))

    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                GrantAdditionalTypesToGroup(filter = artifacts, addSubtypes = listOf("Equipment")),
                GrantStaticAbility(
                    ability = GrantActivatedAbility(
                        ability = ActivatedAbility.equip(ManaCost.parse("{1}")),
                        filter = GroupFilter.source()
                    ),
                    filter = artifacts
                ),
                GrantStaticAbility(
                    ability = ModifyStats(1, 0, GroupFilter.attachedCreature()),
                    filter = artifacts
                )
            )
        )
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Randy Gallegos"
        flavorText = "\"What's your plan? Some clever sciencey-spacey thing I won't understand?\""
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24b5c60e-f2f5-40d7-8713-edc3ecedb5e0.jpg?1783914656"
        ruling("2023-10-13", "While Dan is on the battlefield, an Aura enchantment that somehow becomes an artifact in addition to its other types will also become an Equipment. Any of its abilities that refer to either \"enchanted creature\" or \"equipped creature\" refer to the creature it's currently attached to. It can be attached to other creatures using its equip ability. If you try to attach the Aura Equipment to a creature it can't legally be attached to, it remains where it is. If the creature it's attached to becomes an illegal permanent for it to enchant, the Aura Equipment will be put into its owner's graveyard as a state-based action.")
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "An Equipment that's also a creature can't be equipped to anything unless it has the reconfigure ability.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "If an artifact affected by Dan Lewis later becomes a creature, Dan's effect no longer applies to it. That artifact will stop being an Equipment and become unattached from any creature it was attached to; it will remain on the battlefield. The same thing happens if Dan leaves the battlefield.")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "The affected artifacts retain their other types and abilities.")
    }
}
