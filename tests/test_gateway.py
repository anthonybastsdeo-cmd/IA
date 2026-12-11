import unittest
from server.gateway import catalog, Budget
class GatewayTests(unittest.TestCase):
    def test_fail_closed(self):
        config=[{'id':'a','zero_cost':True,'teen_eligible':True},{'id':'b','zero_cost':True},{'id':'c','zero_cost':False,'teen_eligible':True},{'id':'d','zero_cost':True,'teen_eligible':True}]
        self.assertEqual([x['id'] for x in catalog(config, {'a','b','c'})], ['a'])
    def test_cap_and_duplicates(self):
        config=[{'id':str(i),'zero_cost':True,'teen_eligible':True} for i in range(110)]
        self.assertEqual(len(catalog(config+config, {str(i) for i in range(110)})),69)
    def test_budget(self):
        b=Budget(2);self.assertTrue(b.take());self.assertTrue(b.take());self.assertFalse(b.take())
if __name__=='__main__':unittest.main()
