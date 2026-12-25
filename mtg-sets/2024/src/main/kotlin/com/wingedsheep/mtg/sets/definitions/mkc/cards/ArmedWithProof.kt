package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ArmedWithProof = card("Armed with Proof") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, investigate twice. (To investigate, create a Clue token. It's an " +
        "artifact with \"{2}, Sacrifice this token: Draw a card.\")\n" +
        "Clues you control are Equipment in addition to their other types and have \"Equipped creature gets " +
        "+2/+0\" and equip {2}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Investigate(2)
    }

    val clues = GroupFilter(GameObjectFilter.Permanent.withSubtype("Clue").youControl())

    staticAbility {
        ability = GrantSubtype("Equipment", clues)
    }

    staticAbility {
        ability = GrantStaticAbility(ModifyStats(2, 0, Filters.EquippedCreature), clues)
    }

    staticAbility {
        ability = GrantActivatedAbility(ActivatedAbility.equip(ManaCost.parse("{2}")), clues)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e75470f-fe57-4b6e-a76b-5daf9d9caf0b.jpg?1783913052"
        ruling("2024-02-02", "Some abilities trigger \"whenever you sacrifice a Clue\". Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue's activated ability.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it's never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "An Equipment without reconfigure that's also a creature can't be attached to anything. You can activate its equip ability, but it won't become attached. For example, if you control both Red Herring and Armed with Proof, Red Herring will be an Artifact Creature – Clue Equipment Fish with \"Equipped creature gets +2/+0\" and equip {2}, but activating its equip ability won't result in it becoming attached to the target creature.")
        ruling("2024-02-02", "If you control more than one Armed with Proof, creatures equipped with Clue Equipment will get +2/+0 for each Armed with Proof you control. The equip cost is still {2}.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Clue tokens.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth's activated ability.")
        ruling("2024-02-02", "Clues stop being Equipment if Armed with Proof leaves the battlefield. If any of them are attached to creatures at that time, they become unattached.")
        ruling("2024-02-02", "You can't sacrifice a Clue to pay multiple costs. For example, you can't sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth's ability.")
    }
}
