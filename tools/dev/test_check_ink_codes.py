import unittest

import check_ink_codes as ink


class DisplayCodesTest(unittest.TestCase):
    def test_kit_codes_are_distinct(self):
        codes = ink.kit_codes(ink.EPD.read_text(encoding="utf-8"))
        self.assertTrue(ink.ALIASES.keys() <= codes.keys())
        self.assertEqual(len(codes), len(set(codes.values())))

    def test_matches_named_fields_and_detects_swaps(self):
        source = "public static int GET_PEN_STATE = 12;\npublic static int SET_SCREEN_HANDWRITING_PEN_STATE = 34;"
        self.assertEqual([], list(ink.differences({"GET_PEN_STATE": 12, "SET_PEN_STATE": 34}, source)))
        self.assertEqual(2, len(list(ink.differences({"GET_PEN_STATE": 34, "SET_PEN_STATE": 12}, source))))

    def test_missing_and_symbolic_fields_fail_closed(self):
        codes = {"GET_MAX_TOUCH_PRESSURE": 1048618, "GET_PEN_STATE": 1048643}
        self.assertEqual(2, len(list(ink.differences(codes, "public static int GET_MAX_TOUCH_PRESSURE = NanMap.START_VAR;"))))
        with self.assertRaises(ValueError):
            ink.kit_codes("object Code { }")
